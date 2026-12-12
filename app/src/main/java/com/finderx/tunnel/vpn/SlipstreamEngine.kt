package com.finderx.tunnel.vpn

import com.finderx.tunnel.data.Profile
import java.io.File

/**
 * Slipstream (EndPositive/slipstream) client as a bundled native binary.
 *
 * The client binary ships in jniLibs as libslipstream.so so Android
 * extracts it to nativeLibraryDir with execute permission. It opens a
 * local TCP listener; each connection is carried over DNS (QUIC
 * multipath across all --resolver paths) to the slipstream-server,
 * whose fixed target is the real upstream (e.g. VLESS on the VPS).
 * Xray then dials 127.0.0.1:[XrayConfig.DNSTT_PORT] exactly like the
 * DNSTT chain.
 *
 * Socket protection: the child process runs under the app UID, and
 * AlphaVpnService excludes the own app from the TUN, so resolver
 * traffic bypasses the tunnel the same way DNSTT's protected sockets do.
 */
object SlipstreamEngine {

    @Volatile
    private var process: Process? = null

    @Volatile
    private var logThread: Thread? = null

    val running: Boolean
        get() = process?.isAlive == true

    /**
     * Resolver list for a profile: comma/space separated IPs or host:port
     * in [Profile.resolver]; DoH URLs are not usable by slipstream and are
     * dropped. Defaults to Google + Google secondary when nothing usable
     * is configured.
     */
    fun resolvers(profile: Profile): List<String> {
        val parsed = profile.resolver
            .split(',', ' ', ';', '\n')
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("http", ignoreCase = true) }
        return parsed.ifEmpty { listOf("8.8.8.8", "8.8.4.4") }
    }

    fun start(profile: Profile, nativeLibraryDir: File?) {
        stop()
        val binary = nativeLibraryDir?.let { File(it, "libslipstream.so") }
        if (binary == null || !binary.exists()) {
            throw IllegalStateException(
                "Slipstream engine binary missing for this ABI " +
                    "(arm64 only) — use the arm64 APK"
            )
        }
        val resolvers = resolvers(profile)
        val command = mutableListOf(
            binary.absolutePath,
            "--tcp-listen-port", XrayConfig.DNSTT_PORT.toString(),
            "--domain", profile.domain.trim()
        )
        resolvers.forEach { command += listOf("--resolver", it) }
        LogStore.log(
            "SLIPSTREAM",
            "Starting slipstream-client: domain ${profile.domain}, " +
                "resolvers ${resolvers.joinToString(", ")}, " +
                "local TCP 127.0.0.1:${XrayConfig.DNSTT_PORT}"
        )
        val proc = ProcessBuilder(command)
            .redirectErrorStream(true)
            .start()
        process = proc
        logThread = Thread {
            runCatching {
                proc.inputStream.bufferedReader().forEachLine { line ->
                    val text = line.trim()
                    if (text.isNotEmpty()) LogStore.log("SLIPSTREAM", text.take(300))
                }
            }
            if (process === proc) {
                LogStore.log("SLIPSTREAM", "slipstream-client exited")
            }
        }.apply { isDaemon = true; start() }
        // Give the listener a moment; Xray dials it per connection, and
        // the probe retries, so a slow QUIC handshake is not fatal here.
        Thread.sleep(800)
        if (!proc.isAlive) {
            throw IllegalStateException(
                "slipstream-client exited immediately — check domain/resolvers (see SLIPSTREAM logs)"
            )
        }
        LogStore.log("SLIPSTREAM", "Slipstream pipe up: ${profile.domain} via ${resolvers.joinToString(", ")}")
    }

    fun stop() {
        val proc = process
        process = null
        logThread?.interrupt()
        logThread = null
        if (proc != null) {
            runCatching { proc.destroy() }
            runCatching {
                if (!proc.waitFor(2, java.util.concurrent.TimeUnit.SECONDS)) {
                    proc.destroyForcibly()
                }
            }
        }
    }
}
