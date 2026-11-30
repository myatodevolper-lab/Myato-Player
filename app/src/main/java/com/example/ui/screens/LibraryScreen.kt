package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.ui.components.MangaCard
import com.example.ui.components.PulsingBox
import com.example.ui.theme.LocalAnimeTheme
import com.example.ui.viewmodel.LibrarySortOption
import java.util.Locale

@Composable
fun LibraryScreen(
    allSongs: List<Song>,
    favoriteSongs: List<Song>,
    recentlyAddedSongs: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    playlists: List<Playlist>,
    sortOption: LibrarySortOption,
    onSortChange: (LibrarySortOption) -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onAddSongToPlaylist: (Long, Long) -> Unit,
    onDeleteSong: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAnimeTheme.current

    val categories = listOf(
        "Todas as Músicas",
        "Álbuns",
        "Artistas",
        "Pastas",
        "Músicas Curtidas",
        "Adicionadas Recentemente"
    )

    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    var showSortMenu by remember { mutableStateOf(false) }

    // Dialog state for adding song to playlist
    var songForPlaylistDialog by remember { mutableStateOf<Song?>(null) }

    // Filter displayed songs based on selected category tab
    val displayedSongs = when (selectedCategoryIndex) {
        0 -> allSongs
        1 -> allSongs.sortedBy { it.album }
        2 -> allSongs.sortedBy { it.artist }
        3 -> allSongs // grouped by folder/source
        4 -> favoriteSongs
        5 -> recentlyAddedSongs
        else -> allSongs
    }

    // Apply sorting
    val sortedSongs = when (sortOption) {
        LibrarySortOption.TITLE -> displayedSongs.sortedBy { it.title.lowercase() }
        LibrarySortOption.ARTIST -> displayedSongs.sortedBy { it.artist.lowercase() }
        LibrarySortOption.DURATION -> displayedSongs.sortedByDescending { it.durationMs }
        LibrarySortOption.DATE_ADDED -> displayedSongs.sortedByDescending { it.dateAdded }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(theme.backgroundColor)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Biblioteca Musical",
                    color = theme.onSurfaceColor,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "${sortedSongs.size} faixas offline disponíveis",
                    color = theme.accentColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Sort Menu
            Box {
                IconButton(
                    onClick = { showSortMenu = true },
                    modifier = Modifier.testTag("library_sort_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Sort,
                        contentDescription = "Ordenar biblioteca",
                        tint = theme.accentColor
                    )
                }

                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false },
                    modifier = Modifier.background(theme.surfaceColor)
                ) {
                    LibrarySortOption.values().forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option.displayName,
                                    color = if (option == sortOption) theme.accentColor else theme.onSurfaceColor,
                                    fontWeight = if (option == sortOption) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                onSortChange(option)
                                showSortMenu = false
                            }
                        )
                    }
                }
            }
        }

        // Category Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedCategoryIndex,
            containerColor = theme.backgroundColor,
            contentColor = theme.accentColor,
            edgePadding = 20.dp,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedCategoryIndex]),
                    height = 2.5.dp,
                    color = theme.accentColor
                )
            },
            divider = {}
        ) {
            categories.forEachIndexed { index, title ->
                Tab(
                    selected = selectedCategoryIndex == index,
                    onClick = { selectedCategoryIndex = index },
                    text = {
                        Text(
                            text = title,
                            fontSize = 13.sp,
                            fontWeight = if (selectedCategoryIndex == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedCategoryIndex == index) theme.accentColor else theme.onSurfaceColor.copy(alpha = 0.6f)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Song List
        if (sortedSongs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = theme.primaryColor.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Nenhuma música nesta categoria",
                        color = theme.onSurfaceColor.copy(alpha = 0.7f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp)
            ) {
                items(sortedSongs, key = { it.id }) { song ->
                    val isPlayingThis = isPlaying && currentSong?.id == song.id
                    var showItemMenu by remember { mutableStateOf(false) }

                    MangaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onPlaySong(song, sortedSongs) }
                            .testTag("song_item_${song.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Icon / Wave indicator
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isPlayingThis) theme.primaryColor else theme.surfaceColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Default.Equalizer else Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = if (isPlayingThis) Color.White else theme.accentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Metadata
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    color = if (isPlayingThis) theme.accentColor else theme.onSurfaceColor,
                                    fontSize = 14.sp,
                                    fontWeight = if (isPlayingThis) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${song.artist} • ${song.album}",
                                    color = theme.onSurfaceColor.copy(alpha = 0.55f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Format badge
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = theme.surfaceColor
                            ) {
                                Text(
                                    text = song.format,
                                    color = theme.primaryColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Favorite
                            IconButton(
                                onClick = { onToggleFavorite(song) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                PulsingBox(isPulsing = song.isFavorite) {
                                    Icon(
                                        imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favorito",
                                        tint = if (song.isFavorite) theme.accentColor else theme.onSurfaceColor.copy(alpha = 0.4f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // More Menu
                            Box {
                                IconButton(
                                    onClick = { showItemMenu = true },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Mais opções",
                                        tint = theme.onSurfaceColor.copy(alpha = 0.6f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showItemMenu,
                                    onDismissRequest = { showItemMenu = false },
                                    modifier = Modifier.background(theme.surfaceColor)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Tocar Agora", color = theme.onSurfaceColor) },
                                        leadingIcon = { Icon(Icons.Default.PlayArrow, null, tint = theme.accentColor) },
                                        onClick = {
                                            onPlaySong(song, sortedSongs)
                                            showItemMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Adicionar à Playlist", color = theme.onSurfaceColor) },
                                        leadingIcon = { Icon(Icons.Default.PlaylistAdd, null, tint = theme.accentColor) },
                                        onClick = {
                                            songForPlaylistDialog = song
                                            showItemMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Excluir da Biblioteca", color = Color(0xFFFF5252)) },
                                        leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF5252)) },
                                        onClick = {
                                            onDeleteSong(song)
                                            showItemMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add To Playlist Modal Dialog
    if (songForPlaylistDialog != null) {
        val songToAdd = songForPlaylistDialog!!
        val userPlaylists = playlists.filter { !it.isSystem }

        AlertDialog(
            onDismissRequest = { songForPlaylistDialog = null },
            containerColor = theme.surfaceColor,
            title = {
                Text(
                    text = "Adicionar à Playlist",
                    color = theme.onSurfaceColor,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Faixa: ${songToAdd.title}",
                        color = theme.accentColor,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (userPlaylists.isEmpty()) {
                        Text(
                            text = "Nenhuma playlist personalizada criada ainda. Crie uma na aba Playlists!",
                            color = theme.onSurfaceColor.copy(alpha = 0.6f),
                            fontSize = 13.sp
                        )
                    } else {
                        LazyColumn(modifier = Modifier.height(200.dp)) {
                            items(userPlaylists) { pl ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            onAddSongToPlaylist(pl.id, songToAdd.id)
                                            songForPlaylistDialog = null
                                        }
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlaylistAdd,
                                        contentDescription = null,
                                        tint = theme.accentColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = pl.name,
                                        color = theme.onSurfaceColor,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { songForPlaylistDialog = null }) {
                    Text("Fechar", color = theme.accentColor)
                }
            }
        )
    }
}
