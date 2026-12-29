package com.animewalls.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AnimeWallsDarkScheme = darkColorScheme(
    primary = AmethystPrimary,
    onPrimary = Color(0xFF140424),
    primaryContainer = Color(0xFF3B1A6E),
    onPrimaryContainer = Color(0xFFF3E8FF),
    secondary = OrchidSecondary,
    onSecondary = Color(0xFF1F0A38),
    secondaryContainer = Color(0xFF2B174F),
    onSecondaryContainer = Color(0xFFE9D5FF),
    tertiary = IndigoTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF1F2357),
    onTertiaryContainer = Color(0xFFE0E7FF),
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = MidnightBase,
    onSurface = TextPrimary,
    surfaceVariant = DeepPlum,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = Color(0xFF0E091C),
    surfaceContainer = DeepPlum,
    surfaceContainerHigh = ElevatedPlum,
    surfaceContainerHighest = Color(0xFF281B4A),
    outline = SubtleBorder,
    outlineVariant = Color(0xFF20163B),
    error = ErrorRose,
    onError = Color(0xFF2A0510)
)

private val AnimeWallsShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AnimeWallsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AnimeWallsDarkScheme,
        typography = AnimeWallsTypography,
        shapes = AnimeWallsShapes,
        content = content
    )
}
