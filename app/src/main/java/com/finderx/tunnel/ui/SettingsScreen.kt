package com.finderx.tunnel.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finderx.tunnel.data.AppSettings
import com.finderx.tunnel.theme.SeedColor
import androidx.compose.material3.Button
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.finderx.tunnel.update.Updater
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(settings: AppSettings, onUpdate: ((AppSettings) -> AppSettings) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Text("Appearance", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp))

        SettingRow("Dark theme", "AMOLED matte by default") {
            Switch(checked = settings.dark, onCheckedChange = { v -> onUpdate { it.copy(dark = v) } })
        }
        SettingRow("Pure black (AMOLED)", "True-black background in dark theme") {
            Switch(checked = settings.amoled, enabled = settings.dark, onCheckedChange = { v -> onUpdate { it.copy(amoled = v) } })
        }
        SettingRow("Dynamic colour", "Colours from your wallpaper (Android 12+)") {
            Switch(checked = settings.dynamicColor, onCheckedChange = { v -> onUpdate { it.copy(dynamicColor = v) } })
        }

        Text("Accent colour", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            SeedColor.entries.forEach { seed ->
                val selected = settings.seedName == seed.label && !settings.dynamicColor
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(seed.seed)
                        .border(if (selected) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                        .clickable { onUpdate { it.copy(seedName = seed.label, dynamicColor = false) } },
                    contentAlignment = Alignment.Center
                ) {}
            }
        }
        Text(
            SeedColor.entries.firstOrNull { it.label == settings.seedName }?.label ?: settings.seedName,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 6.dp)
        )

        Text("About", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 16.dp))
        Text("FinderX Tunnel 1.2.0 — bring your own server.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var updateText by remember { mutableStateOf("Check for updates") }
        var updateUrl by remember { mutableStateOf<String?>(null) }
        Button(
            onClick = {
                val url = updateUrl
                if (url != null) {
                    Updater.openDownload(context, url)
                } else {
                    updateText = "Checking…"
                    scope.launch {
                        val info = Updater.check(11)
                        if (info == null) {
                            updateText = "Up to date"
                        } else {
                            updateText = "Update to ${info.versionName}"
                            updateUrl = info.apkUrl
                        }
                    }
                }
            },
            modifier = Modifier.padding(top = 12.dp)
        ) { Text(updateText) }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, control: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        control()
    }
}
