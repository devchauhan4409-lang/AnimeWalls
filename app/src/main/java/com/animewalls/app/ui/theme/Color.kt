package com.animewalls.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val ObsidianVoid = Color(0xFF06050B)
val MidnightBase = Color(0xFF0C0818)
val DeepPlum = Color(0xFF150E2A)
val ElevatedPlum = Color(0xFF1D1338)
val GlassSurface = Color(0xCC140E26)
val GlassBorder = Color(0x38C084FC)
val SubtleBorder = Color(0xFF281C47)
val HighContrastBorder = Color(0xFFA855F7)

val AmethystPrimary = Color(0xFFA855F7)
val OrchidSecondary = Color(0xFFC084FC)
val IndigoTertiary = Color(0xFF6366F1)
val NeonMagenta = Color(0xFFE879F9)
val HeartCrimson = Color(0xFFFF4D8D)
val SuccessMint = Color(0xFF34D399)
val ErrorRose = Color(0xFFFB7185)

val TextPrimary = Color(0xFFF6F3FF)
val TextSecondary = Color(0xFFA699C2)
val TextTertiary = Color(0xFF6F628B)

val AppBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF090612),
        Color(0xFF0E081F),
        Color(0xFF06040A)
    )
)

val AccentButtonBrush = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF7C3AED),
        Color(0xFFA855F7),
        Color(0xFFC084FC)
    )
)

val CardScrimBrush = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        Color(0x1105030A),
        Color(0xB8080512),
        Color(0xF006040C)
    )
)
