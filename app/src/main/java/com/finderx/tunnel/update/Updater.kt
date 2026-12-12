package com.finderx.tunnel.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

/** FinderX-style updater: checks latest.json on GitHub Releases. */
object Updater {
    private const val LATEST_URL =
        "https://github.com/trigco/FinderX-Tunnel/releases/latest/download/latest.json"

    data class UpdateInfo(val versionName: String, val versionCode: Int, val apkUrl: String, val notes: String)

    suspend fun check(currentCode: Int): UpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val json = JSONObject(URL(LATEST_URL).readText())
            val code = json.optInt("versionCode", 0)
            if (code <= currentCode) return@runCatching null
            UpdateInfo(
                versionName = json.optString("versionName"),
                versionCode = code,
                apkUrl = json.optString("apkUrl"),
                notes = json.optString("notes")
            )
        }.getOrNull()
    }

    @Volatile var downloadProgress: Int = -1

    fun openDownload(context: Context, url: String) {
        // In-app download + install, FinderX style — no browser page.
        Thread {
            runCatching {
                downloadProgress = 0
                val dir = java.io.File(context.cacheDir, "updates").apply { mkdirs() }
                val apk = java.io.File(dir, "finderx-tunnel-update.apk")
                val conn = URL(url).openConnection() as java.net.HttpURLConnection
                conn.instanceFollowRedirects = true
                conn.connect()
                val total = conn.contentLengthLong
                conn.inputStream.use { input ->
                    apk.outputStream().use { output ->
                        val buf = ByteArray(65536)
                        var done = 0L
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            output.write(buf, 0, n)
                            done += n
                            if (total > 0) downloadProgress = (done * 100 / total).toInt()
                        }
                    }
                }
                downloadProgress = 100
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    context, "com.finderx.tunnel.fileprovider", apk
                )
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(intent)
            }
        }.start()
    }
}
