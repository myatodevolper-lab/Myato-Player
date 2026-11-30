package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.RepeatMode
import com.example.data.model.Song
import com.example.ui.theme.LocalAnimeTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenPlayerSheet(
    isOpen: Boolean,
    currentSong: Song?,
    isPlaying: Boolean,
    currentPositionMs: Long,
    durationMs: Long,
    repeatMode: RepeatMode,
    isShuffle: Boolean,
    volume: Float,
    spectrumData: List<Float>,
    queue: List<Song>,
    onClose: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenEqualizer: () -> Unit,
    onPlayQueueSong: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAnimeTheme.current
    var isDraggingSlider by remember { mutableStateOf(false) }
    var dragPositionMs by remember { mutableFloatStateOf(0f) }
    var showQueueModal by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = isOpen && currentSong != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
    ) {
        if (currentSong == null) return@AnimatedVisibility

        val effectivePosition = if (isDraggingSlider) dragPositionMs.toLong() else currentPositionMs
        val safeDuration = durationMs.coerceAtLeast(1L)
        val progressFraction = (effectivePosition.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)

        Surface(
            modifier = modifier.fillMaxSize(),
            color = theme.backgroundColor
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                theme.surfaceColor,
                                theme.backgroundColor,
                                theme.primaryContainerColor.copy(alpha = 0.35f)
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .padding(top = 40.dp, bottom = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // 1. Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("player_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Recolher player",
                                tint = theme.onSurfaceColor,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "REPRODUZINDO AGORA",
                                color = theme.accentColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = theme.name,
                                color = theme.onSurfaceColor.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        Row {
                            IconButton(
                                onClick = onOpenEqualizer,
                                modifier = Modifier.testTag("player_equalizer_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Equalizer,
                                    contentDescription = "Equalizador",
                                    tint = theme.accentColor,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            IconButton(
                                onClick = { showQueueModal = true },
                                modifier = Modifier.testTag("player_queue_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QueueMusic,
                                    contentDescription = "Fila de reprodução",
                                    tint = theme.onSurfaceColor,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

                    // 2. Hero Artwork (Manga Frame Aesthetic)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(290.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(theme.cardColor)
                            .border(2.dp, theme.primaryColor, RoundedCornerShape(24.dp))
                            .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = theme.glowColor),
                        contentAlignment = Alignment.Center
                    ) {
                        if (currentSong.albumArtUri != null) {
                            AsyncImage(
                                model = currentSong.albumArtUri,
                                contentDescription = "Capa do Álbum",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else if (theme.customImageRes != null) {
                            Image(
                                painter = painterResource(theme.customImageRes),
                                contentDescription = "Yu The Boxer Hero Art",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(R.drawable.ic_myatomusic),
                                contentDescription = "MyatoMusic",
                                modifier = Modifier.size(140.dp),
                                contentScale = ContentScale.Fit
                            )
                        }

                        // Subtle manga speedline overlay frame
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
                        )
                    }

                    // 3. Track Info & Favorite
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentSong.title,
                                color = theme.onSurfaceColor,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${currentSong.artist} • ${currentSong.album}",
                                color = theme.accentColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { onToggleFavorite(currentSong) },
                            modifier = Modifier.testTag("player_favorite_button")
                        ) {
                            PulsingBox(isPulsing = currentSong.isFavorite) {
                                Icon(
                                    imageVector = if (currentSong.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = if (currentSong.isFavorite) "Remover favorito" else "Favoritar",
                                    tint = if (currentSong.isFavorite) theme.accentColor else theme.onSurfaceColor.copy(alpha = 0.5f),
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    // 4. Waveform Audio Visualizer
                    WaveformVisualizer(
                        spectrumData = spectrumData,
                        isPlaying = isPlaying,
                        height = 42.dp,
                        barCount = 24
                    )

                    // 5. Seek Bar & Timestamps
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Slider(
                            value = progressFraction,
                            onValueChange = { fraction ->
                                isDraggingSlider = true
                                dragPositionMs = fraction * safeDuration
                            },
                            onValueChangeFinished = {
                                isDraggingSlider = false
                                onSeekTo(dragPositionMs.toLong())
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = theme.accentColor,
                                activeTrackColor = theme.primaryColor,
                                inactiveTrackColor = theme.cardColor
                            ),
                            modifier = Modifier.testTag("player_seek_slider")
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatDuration(effectivePosition),
                                color = theme.onSurfaceColor.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                            Text(
                                text = formatDuration(safeDuration),
                                color = theme.onSurfaceColor.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    // 6. Playback Controls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Shuffle
                        IconButton(
                            onClick = onToggleShuffle,
                            modifier = Modifier.testTag("player_shuffle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = "Aleatório",
                                tint = if (isShuffle) theme.accentColor else theme.onSurfaceColor.copy(alpha = 0.4f),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Previous
                        IconButton(
                            onClick = onPrevious,
                            modifier = Modifier.testTag("player_previous_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Música anterior",
                                tint = theme.onSurfaceColor,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        // Play/Pause Hero Button
                        AnimatedPressBox(
                            onClick = onPlayPause,
                            modifier = Modifier.testTag("player_play_pause_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(theme.primaryColor)
                                    .border(2.dp, theme.accentColor, CircleShape)
                                    .shadow(12.dp, CircleShape, spotColor = theme.glowColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Pausar" else "Reproduzir",
                                    tint = Color.White,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        }

                        // Next
                        IconButton(
                            onClick = onNext,
                            modifier = Modifier.testTag("player_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Próxima música",
                                tint = theme.onSurfaceColor,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        // Repeat
                        IconButton(
                            onClick = onToggleRepeat,
                            modifier = Modifier.testTag("player_repeat_button")
                        ) {
                            val (repeatIcon, repeatTint) = when (repeatMode) {
                                RepeatMode.OFF -> Icons.Default.Repeat to theme.onSurfaceColor.copy(alpha = 0.4f)
                                RepeatMode.ALL -> Icons.Default.Repeat to theme.accentColor
                                RepeatMode.ONE -> Icons.Default.RepeatOne to theme.accentColor
                            }
                            Icon(
                                imageVector = repeatIcon,
                                contentDescription = "Modo repetição",
                                tint = repeatTint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // 7. Volume Slider
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeDown,
                            contentDescription = "Volume Baixo",
                            tint = theme.onSurfaceColor.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                        Slider(
                            value = volume,
                            onValueChange = onVolumeChange,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                                .testTag("player_volume_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = theme.accentColor,
                                activeTrackColor = theme.accentColor,
                                inactiveTrackColor = theme.cardColor
                            )
                        )
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Volume Alto",
                            tint = theme.onSurfaceColor.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    // Queue Bottom Sheet Modal
    if (showQueueModal) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQueueModal = false },
            sheetState = sheetState,
            containerColor = theme.surfaceColor,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(theme.onSurfaceColor.copy(alpha = 0.3f))
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Fila de Reprodução (${queue.size} faixas)",
                    color = theme.onSurfaceColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                LazyColumn(modifier = Modifier.height(380.dp)) {
                    items(queue) { song ->
                        val isThisSongPlaying = song.id == currentSong?.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isThisSongPlaying) theme.cardColor else Color.Transparent)
                                .clickable {
                                    onPlayQueueSong(song)
                                    showQueueModal = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isThisSongPlaying) {
                                Icon(
                                    imageVector = Icons.Default.Equalizer,
                                    contentDescription = "Tocando",
                                    tint = theme.accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    color = if (isThisSongPlaying) theme.accentColor else theme.onSurfaceColor,
                                    fontSize = 14.sp,
                                    fontWeight = if (isThisSongPlaying) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = song.artist,
                                    color = theme.onSurfaceColor.copy(alpha = 0.6f),
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = formatDuration(song.durationMs),
                                color = theme.onSurfaceColor.copy(alpha = 0.5f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}
