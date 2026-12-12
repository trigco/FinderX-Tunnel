package com.finderx.tunnel.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val logoScale = remember { Animatable(0.6f) }
    val textAlpha = remember { Animatable(0f) }
    val primary = MaterialTheme.colorScheme.primary
    val onBg = MaterialTheme.colorScheme.onBackground
    LaunchedEffect(Unit) {
        launch { logoScale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
        launch { delay(350); textAlpha.animateTo(1f, tween(700)) }
        delay(1700)
        onDone()
    }
    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(120.dp).scale(logoScale.value)) {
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
                drawPath(hex, primary, style = Stroke(width = w * 0.045f))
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
            Spacer(Modifier.height(22.dp))
            Text(
                "FinderX Tunnel",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = onBg,
                modifier = Modifier.alpha(textAlpha.value)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "PREMIUM DNS TUNNEL",
                style = MaterialTheme.typography.labelMedium,
                color = primary,
                modifier = Modifier.alpha(textAlpha.value)
            )
        }
    }
}
