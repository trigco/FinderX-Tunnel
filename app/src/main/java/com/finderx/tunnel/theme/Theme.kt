package com.finderx.tunnel.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.finderx.tunnel.R
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.material.color.utilities.TonalPalette

private val FinderXShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

/** HCT tonal palette from the seed - same colour science as FinderX. */
fun hctTone(seed: Color, tone: Int): Color {
    val argb = android.graphics.Color.argb(
        255, (seed.red * 255).toInt(), (seed.green * 255).toInt(), (seed.blue * 255).toInt()
    )
    return Color(TonalPalette.fromInt(argb).tone(tone))
}

private fun finderXScheme(seed: Color) = darkColorScheme(
    primary = seed,
    onPrimary = Color.Black,
    primaryContainer = hctTone(seed, 24),
    onPrimaryContainer = hctTone(seed, 90),
    secondary = hctTone(seed, 80),
    secondaryContainer = hctTone(seed, 17),
    onSecondaryContainer = hctTone(seed, 90),
    background = hctTone(seed, 4),
    onBackground = Color(0xFFF2F2F5),
    surface = hctTone(seed, 10),
    onSurface = Color(0xFFF2F2F5),
    surfaceVariant = hctTone(seed, 17),
    onSurfaceVariant = Color(0xFFB9C0C4),
    outline = hctTone(seed, 24),
    error = AlphaColors.Error
)

/**
 * FinderX Material 3 Expressive theme: HCT seed palette, tonal
 * surfaces, expressive shapes - identical design language to FinderX.
 */
@Composable
fun FinderXTunnelTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoled: Boolean = true,
    seed: SeedColor = SeedColor.Emerald,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> finderXScheme(seed.seed)
        else -> lightColorScheme(primary = seed.seed, secondary = seed.seed, error = AlphaColors.Error)
    }
    val manrope = FontFamily(
        Font(R.font.manrope_regular, FontWeight.Normal),
        Font(R.font.manrope_semibold, FontWeight.SemiBold),
        Font(R.font.manrope_extrabold, FontWeight.ExtraBold)
    )
    val typography = Typography(
        headlineSmall = TextStyle(fontFamily = manrope, fontWeight = FontWeight.ExtraBold),
        titleMedium = TextStyle(fontFamily = manrope, fontWeight = FontWeight.SemiBold),
        bodyMedium = TextStyle(fontFamily = manrope),
        bodySmall = TextStyle(fontFamily = manrope),
        labelMedium = TextStyle(fontFamily = manrope, fontWeight = FontWeight.SemiBold)
    )
    MaterialTheme(colorScheme = colorScheme, shapes = FinderXShapes, typography = typography, content = content)
}
