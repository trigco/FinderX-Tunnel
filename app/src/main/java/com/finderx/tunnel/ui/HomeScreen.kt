package com.finderx.tunnel.ui

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finderx.tunnel.data.Profile
import com.finderx.tunnel.theme.AlphaColors
import com.finderx.tunnel.vpn.ConnectionCoordinator
import com.finderx.tunnel.vpn.ConnectionState
import com.finderx.tunnel.vpn.LogStore
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Power
import kotlinx.coroutines.delay
import android.net.TrafficStats

@Composable
fun HomeScreen(
    profile: Profile?,
    state: ConnectionState,
    coordinator: ConnectionCoordinator,
    onOpenProfiles: () -> Unit
) {
    val context = LocalContext.current

    fun startConnect() {
        val p = profile ?: return
        coordinator.connect(context, p)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            LogStore.log("VPN", "VPN permission granted")
            startConnect()
        } else {
            LogStore.log("VPN", "VPN permission denied")
            coordinator.onError("VPN permission denied")
        }
    }

    var elapsed by remember { mutableLongStateOf(0L) }
    var downSpeed by remember { mutableLongStateOf(0L) }
    var upSpeed by remember { mutableLongStateOf(0L) }
    LaunchedEffect(state) {
        if (state is ConnectionState.Connected) {
            var lastRx = TrafficStats.getTotalRxBytes()
            var lastTx = TrafficStats.getTotalTxBytes()
            while (true) {
                delay(1000)
                val rx = TrafficStats.getTotalRxBytes()
                val tx = TrafficStats.getTotalTxBytes()
                downSpeed = (rx - lastRx).coerceAtLeast(0)
                upSpeed = (tx - lastTx).coerceAtLeast(0)
                lastRx = rx; lastTx = tx
            }
        } else { downSpeed = 0; upSpeed = 0 }
    }
    LaunchedEffect(state) {
        if (state is ConnectionState.Connected) {
            while (true) {
                elapsed = System.currentTimeMillis() - state.sinceMillis
                delay(1000)
            }
        } else {
            elapsed = 0L
        }
    }

    val statusText = when (state) {
        is ConnectionState.Disconnected -> "Disconnected"
        is ConnectionState.Connecting -> "Connecting…"
        is ConnectionState.Connected -> "Connected"
        is ConnectionState.Error -> state.message
    }
    val statusColor = when (state) {
        is ConnectionState.Connected -> AlphaColors.Connected
        is ConnectionState.Connecting -> AlphaColors.Connecting
        is ConnectionState.Error -> AlphaColors.Error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val isActive = state is ConnectionState.Connected || state is ConnectionState.Connecting

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Text("FinderX Tunnel", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(40.dp))

        Box(
            modifier = Modifier
                .size(190.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(3.dp, statusColor, CircleShape)
                .clickable(enabled = profile != null) {
                    if (isActive) {
                        coordinator.disconnect(context)
                    } else {
                        val intent: Intent? = VpnService.prepare(context)
                        if (intent != null) permissionLauncher.launch(intent) else startConnect()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Lucide.Power,
                contentDescription = "Connect",
                modifier = Modifier.size(72.dp),
                tint = statusColor
            )
        }

        Spacer(Modifier.height(20.dp))
        Text(statusText, style = MaterialTheme.typography.titleMedium, color = statusColor)
        if (state is ConnectionState.Connected) {
            Text(
                formatElapsed(elapsed),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatBlock("Download", formatSpeed(downSpeed))
                StatBlock("Upload", formatSpeed(upSpeed))
            }
            Text(
                "Engine live · SOCKS 127.0.0.1:10808 · TUN routing on",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 14.dp)
            )
        }

        Spacer(Modifier.height(28.dp))
        Card(
            modifier = Modifier.fillMaxWidth().clickable { onOpenProfiles() },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Selected profile", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (profile == null) {
                    Text("No profile yet — tap to add one", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
                } else {
                    Text(profile.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
                    Text(
                        "${profile.protocol} · ${profile.address}:${profile.port}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (profile.note.isNotBlank()) {
                        Text(profile.note, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBlock(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
    }
}

private fun formatElapsed(ms: Long): String {
    val totalSec = ms / 1000
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

private fun formatSpeed(bytesPerSec: Long): String = when {
    bytesPerSec < 1024 -> "$bytesPerSec B/s"
    bytesPerSec < 1024 * 1024 -> "%.1f KB/s".format(bytesPerSec / 1024.0)
    else -> "%.2f MB/s".format(bytesPerSec / 1048576.0)
}
