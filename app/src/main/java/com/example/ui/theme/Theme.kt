package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import com.example.data.model.AnimeTheme
import com.example.data.model.AnimeThemePresets

@Composable
fun MyatoMusicTheme(
    animeTheme: AnimeTheme = AnimeThemePresets.BOXER_YU,
    content: @Composable () -> Unit
) {
    // Smoothly animate color scheme transitions when switching between anime themes!
    val animatedPrimary by animateColorAsState(animeTheme.primaryColor, tween(400), label = "primary")
    val animatedPrimaryContainer by animateColorAsState(animeTheme.primaryContainerColor, tween(400), label = "primaryContainer")
    val animatedSecondary by animateColorAsState(animeTheme.secondaryColor, tween(400), label = "secondary")
    val animatedBackground by animateColorAsState(animeTheme.backgroundColor, tween(400), label = "background")
    val animatedSurface by animateColorAsState(animeTheme.surfaceColor, tween(400), label = "surface")
    val animatedCard by animateColorAsState(animeTheme.cardColor, tween(400), label = "card")
    val animatedOnSurface by animateColorAsState(animeTheme.onSurfaceColor, tween(400), label = "onSurface")

    val colorScheme = darkColorScheme(
        primary = animatedPrimary,
        onPrimary = Color.White,
        primaryContainer = animatedPrimaryContainer,
        onPrimaryContainer = Color.White,
        secondary = animatedSecondary,
        onSecondary = Color.White,
        background = animatedBackground,
        onBackground = animatedOnSurface,
        surface = animatedSurface,
        onSurface = animatedOnSurface,
        surfaceVariant = animatedCard,
        onSurfaceVariant = animatedOnSurface.copy(alpha = 0.7f),
        outline = animatedPrimary.copy(alpha = 0.35f)
    )

    CompositionLocalProvider(LocalAnimeTheme provides animeTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
