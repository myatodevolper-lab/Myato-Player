package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AnimeTheme
import com.example.data.model.AnimeThemePresets
import com.example.ui.components.AnimatedPressBox
import com.example.ui.theme.LocalAnimeTheme

@Composable
fun AnimeThemesScreen(
    activeTheme: AnimeTheme,
    onSelectThemePreview: (AnimeTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAnimeTheme.current

    val allThemes = AnimeThemePresets.ALL_THEMES
    val trendingThemes = allThemes.filter { it.isTrending }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxSize()
            .background(theme.backgroundColor),
        contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 120.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item(span = { GridItemSpan(2) }) {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = theme.accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Temas Anime",
                        color = theme.onSurfaceColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Personalização completa da interface • 20 temas exclusivos",
                    color = theme.accentColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Active Theme Card Highlight
        item(span = { GridItemSpan(2) }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                activeTheme.primaryContainerColor,
                                activeTheme.surfaceColor
                            )
                        )
                    )
                    .border(2.dp, activeTheme.accentColor, RoundedCornerShape(18.dp))
                    .padding(16.dp)
                    .testTag("active_theme_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = activeTheme.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "TEMA ATIVADO",
                                color = activeTheme.accentColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeTheme.name,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Personagem: ${activeTheme.character}",
                            color = activeTheme.onSurfaceColor.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }

                    // Swatch dots
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(activeTheme.primaryColor))
                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(activeTheme.secondaryColor))
                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(activeTheme.accentColor))
                    }
                }
            }
        }

        // Section: Em Alta
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Whatshot,
                    contentDescription = null,
                    tint = theme.accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Em Alta — Lançamentos & Populares",
                    color = theme.onSurfaceColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(trendingThemes, key = { "trend_${it.id}" }) { anime ->
            ThemeGridCard(
                theme = anime,
                isActive = anime.id == activeTheme.id,
                onClick = { onSelectThemePreview(anime) }
            )
        }

        // Section: Todos os Temas
        item(span = { GridItemSpan(2) }) {
            Text(
                text = "Catálogo Completo (20 Temas)",
                color = theme.onSurfaceColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
        }

        items(allThemes, key = { "all_${it.id}" }) { anime ->
            ThemeGridCard(
                theme = anime,
                isActive = anime.id == activeTheme.id,
                onClick = { onSelectThemePreview(anime) }
            )
        }
    }
}

@Composable
private fun ThemeGridCard(
    theme: AnimeTheme,
    isActive: Boolean,
    onClick: () -> Unit
) {
    AnimatedPressBox(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("theme_card_${theme.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            theme.primaryContainerColor,
                            theme.surfaceColor
                        )
                    )
                )
                .border(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) theme.accentColor else theme.primaryColor.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(16.dp)
                )
                .shadow(
                    elevation = if (isActive) 8.dp else 0.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = theme.glowColor
                )
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top row with active badge or color dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(theme.primaryColor))
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(theme.secondaryColor))
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(theme.accentColor))
                    }

                    if (isActive) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = theme.primaryColor
                        ) {
                            Text(
                                text = "ATIVO",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Title & Character
                Column {
                    Text(
                        text = theme.name,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = theme.character,
                        color = theme.accentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
