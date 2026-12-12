package com.finderx.tunnel.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finderx.tunnel.update.Updater
import androidx.compose.material3.LinearProgressIndicator
import kotlinx.coroutines.delay.UpdateInfo
import com.finderx.tunnel.update.Updater
import androidx.compose.material3.LinearProgressIndicator
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateSheet(currentVersionCode: Int) {
    var info by remember { mutableStateOf<UpdateInfo?>(null) }
    var dismissed by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(-1) }
    LaunchedEffect(Unit) {
        while (true) {
            progress = Updater.downloadProgress
            delay(300)
        }
    }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        info = Updater.check(currentVersionCode)
    }
    val update = info
    if (update != null && !dismissed) {
        ModalBottomSheet(onDismissRequest = { dismissed = true }) {
            Column(Modifier.fillMaxWidth().padding(24.dp)) {
                Text("Update available", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "FinderX Tunnel ${update.versionName} is ready to install.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (update.notes.isNotBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Text("What's new", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text(update.notes, style = MaterialTheme.typography.bodyMedium)
                }
                if (progress in 0..100) {
                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    Text("Downloading… $progress%", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { dismissed = true }, modifier = Modifier.weight(1f)) { Text("Later") }
                    Spacer(Modifier.padding(horizontal = 6.dp))
                    Button(onClick = { Updater.openDownload(context, update.apkUrl) }, modifier = Modifier.weight(1f)) { Text("Download") }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
