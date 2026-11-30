package com.example.ui.theme

import androidx.compose.runtime.compositionLocalOf
import com.example.data.model.AnimeTheme
import com.example.data.model.AnimeThemePresets

val LocalAnimeTheme = compositionLocalOf<AnimeTheme> {
    AnimeThemePresets.BOXER_YU
}
