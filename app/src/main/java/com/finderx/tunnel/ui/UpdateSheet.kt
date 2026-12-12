package com.finderx.tunnel.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finderx.tunnel.update.Updater
import com.finderx.tunnel.update.Updater.UpdateInfo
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
        ModalBottomSheet(
            onDismissRequest = { dismissed = true },
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo-ish header: hexagon + bolt, same mark as splash/icon.
                val primary = MaterialTheme.colorScheme.primary
                Box(
                    Modifier.size(84.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.size(52.dp)) {
                        val w = size.width; val h = size.height
                        val hex = Path().apply {
                            moveTo(w * 0.5f, h * 0.04f)
                            lineTo(w * 0.92f, h * 0.28f)
                            lineTo(w * 0.92f, h * 0.72f)
                            lineTo(w * 0.5f, h * 0.96f)
                            lineTo(w * 0.08f, h * 0.72f)
                            lineTo(w * 0.08f, h * 0.28f)
                            close()
                        }
                        drawPath(hex, primary, style = Stroke(width = w * 0.05f))
                        val bolt = Path().apply {
                            moveTo(w * 0.56f, h * 0.22f)
                            lineTo(w * 0.34f, h * 0.54f)
                            lineTo(w * 0.48f, h * 0.54f)
                            lineTo(w * 0.42f, h * 0.80f)
                            lineTo(w * 0.68f, h * 0.44f)
                            lineTo(w * 0.53f, h * 0.44f)
                            close()
                        }
                        drawPath(bolt, primary)
                        drawCircle(primary, radius = w * 0.035f, center = Offset(w * 0.5f, h * 0.04f))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Update available",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(8.dp))
                // Version pill
                Box(
                    Modifier.clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        "FinderX Tunnel ${update.versionName}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "A newer build is ready to install.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (update.notes.isNotBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "What's new",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(update.notes, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (progress in 0..100) {
                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Downloading… $progress%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { dismissed = true },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) { Text("Later") }
                    Spacer(Modifier.padding(horizontal = 6.dp))
                    Button(
                        onClick = { Updater.openDownload(context, update.apkUrl) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) { Text("Download") }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
