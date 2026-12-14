package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = Color(0xFF0A2A38),
    onPrimaryContainer = NeonCyan,
    secondary = ElectricEmerald,
    onSecondary = ObsidianVoid,
    secondaryContainer = Color(0xFF0A2E1F),
    onSecondaryContainer = ElectricEmerald,
    tertiary = SolarAmber,
    onTertiary = ObsidianVoid,
    tertiaryContainer = Color(0xFF332508),
    onTertiaryContainer = SolarAmber,
    background = ObsidianVoid,
    onBackground = TextPrimaryDark,
    surface = ObsidianBase,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurface,
    onSurfaceVariant = TextSecondaryDark,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1A2438),
    error = AlertCrimson,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = DeepCyan,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F4FF),
    onPrimaryContainer = Color(0xFF003547),
    secondary = DeepEmerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD2F8E3),
    onSecondaryContainer = Color(0xFF00381C),
    tertiary = DeepAmber,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFECC2),
    onTertiaryContainer = Color(0xFF3D2400),
    background = DaylightBase,
    onBackground = TextPrimaryLight,
    surface = DaylightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = DaylightSurfaceHigh,
    onSurfaceVariant = TextSecondaryLight,
    outline = DaylightBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFD90429),
    onError = Color.White
)

val GeekProbeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GeekProbeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val telemetryColors = if (darkTheme) DarkTelemetryColors else LightTelemetryColors

    CompositionLocalProvider(LocalTelemetryColors provides telemetryColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = GeekProbeShapes,
            content = content
        )
    }
}
