package com.animewalls.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.animewalls.app.ui.theme.AppBackgroundBrush

@Composable
fun CosmicBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackgroundBrush)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x366B21A8),
                        Color(0x143B0764),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.08f),
                    radius = size.width * 0.85f
                ),
                center = Offset(size.width * 0.88f, size.height * 0.08f),
                radius = size.width * 0.85f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x284338CA),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.1f, size.height * 0.55f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.1f, size.height * 0.55f),
                radius = size.width * 0.72f
            )
        }
        content()
    }
}
