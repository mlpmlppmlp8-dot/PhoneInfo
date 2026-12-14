package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Obsidian Cyber-Telemetry Dark Palette
val ObsidianVoid = Color(0xFF06080E)
val ObsidianBase = Color(0xFF0B101B)
val ObsidianSurface = Color(0xFF111827)
val ObsidianSurfaceHigh = Color(0xFF192338)
val ObsidianBorder = Color(0xFF24324E)

// Daylight Precision Light Palette
val DaylightBase = Color(0xFFF3F6FC)
val DaylightSurface = Color(0xFFFFFFFF)
val DaylightSurfaceHigh = Color(0xFFE9EFFA)
val DaylightBorder = Color(0xFFD2DCEB)

// Luminous Precision Accents
val NeonCyan = Color(0xFF00E5FF)
val DeepCyan = Color(0xFF007EA7)
val ElectricEmerald = Color(0xFF00E676)
val DeepEmerald = Color(0xFF00874A)
val SolarAmber = Color(0xFFFFB703)
val DeepAmber = Color(0xFFC27800)
val PlasmaMagenta = Color(0xFFFF2E93)
val DeepMagenta = Color(0xFFC2186A)
val QuantumViolet = Color(0xFF9B72FF)
val DeepViolet = Color(0xFF5D3FD3)
val AlertCrimson = Color(0xFFFF4D6D)

val TextPrimaryDark = Color(0xFFF1F5F9)
val TextSecondaryDark = Color(0xFF94A3B8)
val TextTertiaryDark = Color(0xFF64748B)

val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF475569)
val TextTertiaryLight = Color(0xFF64748B)

@Immutable
data class TelemetryColors(
    val cyan: Color,
    val emerald: Color,
    val amber: Color,
    val magenta: Color,
    val violet: Color,
    val crimson: Color,
    val canvasBackground: Color,
    val cardBackground: Color,
    val cardBackgroundElevated: Color,
    val cardBorder: Color,
    val cardBorderAccent: Color,
    val gridLine: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val isDark: Boolean
)

val DarkTelemetryColors = TelemetryColors(
    cyan = NeonCyan,
    emerald = ElectricEmerald,
    amber = SolarAmber,
    magenta = PlasmaMagenta,
    violet = QuantumViolet,
    crimson = AlertCrimson,
    canvasBackground = ObsidianVoid,
    cardBackground = ObsidianSurface,
    cardBackgroundElevated = ObsidianSurfaceHigh,
    cardBorder = ObsidianBorder,
    cardBorderAccent = NeonCyan.copy(alpha = 0.35f),
    gridLine = Color(0xFF1E293B),
    textPrimary = TextPrimaryDark,
    textSecondary = TextSecondaryDark,
    textMuted = TextTertiaryDark,
    isDark = true
)

val LightTelemetryColors = TelemetryColors(
    cyan = DeepCyan,
    emerald = DeepEmerald,
    amber = DeepAmber,
    magenta = DeepMagenta,
    violet = DeepViolet,
    crimson = Color(0xFFD90429),
    canvasBackground = DaylightBase,
    cardBackground = DaylightSurface,
    cardBackgroundElevated = DaylightSurfaceHigh,
    cardBorder = DaylightBorder,
    cardBorderAccent = DeepCyan.copy(alpha = 0.35f),
    gridLine = Color(0xFFCBD5E1),
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    textMuted = TextTertiaryLight,
    isDark = false
)

val LocalTelemetryColors = staticCompositionLocalOf { DarkTelemetryColors }
