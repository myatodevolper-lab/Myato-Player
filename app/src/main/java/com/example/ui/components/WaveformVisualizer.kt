package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAnimeTheme

@Composable
fun WaveformVisualizer(
    spectrumData: List<Float>,
    modifier: Modifier = Modifier,
    height: Dp = 64.dp,
    barCount: Int = 20,
    isPlaying: Boolean = true
) {
    val theme = LocalAnimeTheme.current

    val primaryColor = theme.primaryColor
    val accentColor = theme.accentColor
    val glowColor = theme.glowColor

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val totalWidth = size.width
        val canvasHeight = size.height
        val barWidth = (totalWidth / barCount) * 0.65f
        val spacing = (totalWidth - (barWidth * barCount)) / (barCount + 1)

        val gradient = Brush.verticalGradient(
            colors = listOf(
                accentColor,
                primaryColor,
                glowColor.copy(alpha = 0.6f)
            ),
            startY = 0f,
            endY = canvasHeight
        )

        for (i in 0 until barCount) {
            val rawAmp = spectrumData.getOrElse(i % spectrumData.size) { 0.15f }
            val amplitude = if (isPlaying) rawAmp.coerceIn(0.08f, 1.0f) else 0.08f
            val barHeight = canvasHeight * amplitude
            val left = spacing + i * (barWidth + spacing)
            val top = canvasHeight - barHeight

            drawRoundRect(
                brush = gradient,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
