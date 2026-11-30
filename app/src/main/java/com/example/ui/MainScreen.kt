package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AnimeThemePreviewDialog
import com.example.ui.components.FullScreenPlayerSheet
import com.example.ui.components.IconSwitchSuccessDialog
import com.example.ui.components.MiniPlayer
import com.example.ui.screens.AnimeThemesScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalAnimeTheme
import com.example.ui.viewmodel.EqualizerViewModel
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.MusicViewModel
import com.example.util.DynamicIconManager

@Composable
fun MainScreen(
    musicViewModel: MusicViewModel,
    equalizerViewModel: EqualizerViewModel,
    modifier: Modifier = Modifier
) {
    val theme = LocalAnimeTheme.current

    val currentTab by musicViewModel.currentTab.collectAsState()
    val isPlayerSheetOpen by musicViewModel.isPlayerSheetOpen.collectAsState()
    val currentSong by musicViewModel.currentSong.collectAsState()
    val isPlaying by musicViewModel.isPlaying.collectAsState()
    val currentPositionMs by musicViewModel.currentPositionMs.collectAsState()
    val durationMs by musicViewModel.durationMs.collectAsState()
    val queue by musicViewModel.queue.collectAsState()
    val repeatMode by musicViewModel.repeatMode.collectAsState()
    val isShuffle by musicViewModel.isShuffle.collectAsState()
    val volume by musicViewModel.volume.collectAsState()
    val spectrumData by musicViewModel.spectrumData.collectAsState()
    val allSongs by musicViewModel.allSongs.collectAsState()
    val favoriteSongs by musicViewModel.favoriteSongs.collectAsState()
    val recentSongs by musicViewModel.recentlyPlayedSongs.collectAsState()
    val playlists by musicViewModel.allPlaylists.collectAsState()
    val totalStorageUsed by musicViewModel.totalStorageUsed.collectAsState()
    val searchQuery by musicViewModel.searchQuery.collectAsState()
    val librarySortOption by musicViewModel.librarySortOption.collectAsState()
    val activeTheme by musicViewModel.activeTheme.collectAsState()
    val themePreview by musicViewModel.themePreview.collectAsState()
    val selectedPlaylist by musicViewModel.selectedPlaylist.collectAsState()
    val selectedPlaylistSongs by musicViewModel.selectedPlaylistSongs.collectAsState()
    val sleepTimerSeconds by musicViewModel.sleepTimerSeconds.collectAsState()
    val animationIntensity by musicViewModel.animationIntensity.collectAsState()
    val hapticEnabled by musicViewModel.hapticEnabled.collectAsState()
    val soundEnabled by musicViewModel.soundEnabled.collectAsState()
    val batterySaverEnabled by musicViewModel.batterySaverEnabled.collectAsState()

    // Dynamic icon and update states
    val activeIconId by musicViewModel.activeIconId.collectAsState()
    val isAutoSyncIconEnabled by musicViewModel.isAutoSyncIconEnabled.collectAsState()
    val appliedThemeConfirmation by musicViewModel.appliedThemeConfirmation.collectAsState()
    val updateInfo by musicViewModel.updateInfo.collectAsState()
    val isCheckingUpdate by musicViewModel.isCheckingUpdate.collectAsState()

    // Subscreen state for Equalizer and Settings
    var isShowingEqualizer by remember { mutableStateOf(false) }
    var isShowingSettings by remember { mutableStateOf(false) }

    // Equalizer View Model states
    val equalizerSettings by equalizerViewModel.equalizerSettings.collectAsState()
    val reverbSettings by equalizerViewModel.reverbSettings.collectAsState()
    val isBypassed by equalizerViewModel.isBypassed.collectAsState()

    // Android Predictive / BackHandler navigation
    BackHandler(enabled = isPlayerSheetOpen || isShowingEqualizer || isShowingSettings || selectedPlaylist != null || currentTab != MainTab.HOME) {
        when {
            isPlayerSheetOpen -> musicViewModel.closePlayerSheet()
            isShowingEqualizer -> isShowingEqualizer = false
            isShowingSettings -> isShowingSettings = false
            selectedPlaylist != null -> musicViewModel.selectPlaylist(null)
            currentTab != MainTab.HOME -> musicViewModel.setTab(MainTab.HOME)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = theme.backgroundColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (!isPlayerSheetOpen && !isShowingEqualizer && !isShowingSettings) {
                Column {
                    // Persistent Mini Player above the Navigation Bar
                    MiniPlayer(
                        currentSong = currentSong,
                        isPlaying = isPlaying,
                        progressMs = currentPositionMs,
                        durationMs = durationMs,
                        onPlayPause = { musicViewModel.togglePlayPause() },
                        onNext = { musicViewModel.playNext() },
                        onToggleFavorite = { musicViewModel.toggleFavorite(it) },
                        onExpand = { musicViewModel.openPlayerSheet() }
                    )

                    // Bottom Navigation Bar with 5 tabs
                    NavigationBar(
                        containerColor = theme.surfaceColor,
                        contentColor = theme.onSurfaceColor,
                        tonalElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(width = 0.5.dp, color = theme.primaryColor.copy(alpha = 0.25f))
                            .testTag("bottom_nav_bar")
                    ) {
                        NavigationBarItem(
                            selected = currentTab == MainTab.HOME,
                            onClick = {
                                musicViewModel.selectPlaylist(null)
                                musicViewModel.setTab(MainTab.HOME)
                            },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Início") },
                            label = { Text("Início", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = theme.accentColor,
                                selectedTextColor = theme.accentColor,
                                indicatorColor = theme.primaryContainerColor,
                                unselectedIconColor = theme.onSurfaceColor.copy(alpha = 0.5f),
                                unselectedTextColor = theme.onSurfaceColor.copy(alpha = 0.5f)
                            )
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.LIBRARY,
                            onClick = {
                                musicViewModel.selectPlaylist(null)
                                musicViewModel.setTab(MainTab.LIBRARY)
                            },
                            icon = { Icon(Icons.Default.LibraryMusic, contentDescription = "Biblioteca") },
                            label = { Text("Biblioteca", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = theme.accentColor,
                                selectedTextColor = theme.accentColor,
                                indicatorColor = theme.primaryContainerColor,
                                unselectedIconColor = theme.onSurfaceColor.copy(alpha = 0.5f),
                                unselectedTextColor = theme.onSurfaceColor.copy(alpha = 0.5f)
                            )
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.PLAYLISTS,
                            onClick = {
                                musicViewModel.setTab(MainTab.PLAYLISTS)
                            },
                            icon = { Icon(Icons.Default.PlaylistPlay, contentDescription = "Playlists") },
                            label = { Text("Playlists", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = theme.accentColor,
                                selectedTextColor = theme.accentColor,
                                indicatorColor = theme.primaryContainerColor,
                                unselectedIconColor = theme.onSurfaceColor.copy(alpha = 0.5f),
                                unselectedTextColor = theme.onSurfaceColor.copy(alpha = 0.5f)
                            )
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.THEMES,
                            onClick = {
                                musicViewModel.selectPlaylist(null)
                                musicViewModel.setTab(MainTab.THEMES)
                            },
                            icon = { Icon(Icons.Default.Palette, contentDescription = "Temas") },
                            label = { Text("Temas", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = theme.accentColor,
                                selectedTextColor = theme.accentColor,
                                indicatorColor = theme.primaryContainerColor,
                                unselectedIconColor = theme.onSurfaceColor.copy(alpha = 0.5f),
                                unselectedTextColor = theme.onSurfaceColor.copy(alpha = 0.5f)
                            )
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.DOWNLOADS,
                            onClick = {
                                musicViewModel.selectPlaylist(null)
                                musicViewModel.setTab(MainTab.DOWNLOADS)
                            },
                            icon = { Icon(Icons.Default.Download, contentDescription = "Downloads") },
                            label = { Text("Offline", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = theme.accentColor,
                                selectedTextColor = theme.accentColor,
                                indicatorColor = theme.primaryContainerColor,
                                unselectedIconColor = theme.onSurfaceColor.copy(alpha = 0.5f),
                                unselectedTextColor = theme.onSurfaceColor.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isShowingEqualizer -> {
                    EqualizerScreen(
                        equalizerSettings = equalizerSettings,
                        reverbSettings = reverbSettings,
                        isBypassed = isBypassed,
                        spectrumData = spectrumData,
                        isPlaying = isPlaying,
                        onBack = { isShowingEqualizer = false },
                        onSetEqualizerEnabled = { equalizerViewModel.setEqualizerEnabled(it) },
                        onSetReverbEnabled = { equalizerViewModel.setReverbEnabled(it) },
                        onApplyPreset = { equalizerViewModel.applyPreset(it) },
                        onSetBandGain = { idx, db -> equalizerViewModel.setBandGain(idx, db) },
                        onSetBassBoost = { equalizerViewModel.setBassBoost(it) },
                        onSetVirtualizer = { equalizerViewModel.setVirtualizer(it) },
                        onSetPreAmpGain = { equalizerViewModel.setPreAmpGain(it) },
                        onSetReverbMode = { equalizerViewModel.setReverbMode(it) },
                        onUpdateReverb = { wetDry, decay, room, pre, damp, diff, stereo ->
                            equalizerViewModel.updateReverb(wetDry, decay, room, pre, damp, diff, stereo)
                        },
                        onToggleBypassComparison = { equalizerViewModel.toggleBypassComparison() },
                        onResetToDefaults = { equalizerViewModel.resetToDefaults() }
                    )
                }

                isShowingSettings -> {
                    SettingsScreen(
                        animationIntensity = animationIntensity,
                        sleepTimerSeconds = sleepTimerSeconds,
                        hapticEnabled = hapticEnabled,
                        soundEnabled = soundEnabled,
                        batterySaverEnabled = batterySaverEnabled,
                        activeIconId = activeIconId,
                        isAutoSyncIconEnabled = isAutoSyncIconEnabled,
                        updateInfo = updateInfo,
                        isCheckingUpdate = isCheckingUpdate,
                        onBack = { isShowingSettings = false },
                        onNavigateToThemes = {
                            isShowingSettings = false
                            musicViewModel.setTab(MainTab.THEMES)
                        },
                        onNavigateToEqualizer = {
                            isShowingSettings = false
                            isShowingEqualizer = true
                        },
                        onSetAnimationIntensity = { musicViewModel.setAnimationIntensity(it) },
                        onSetSleepTimer = { musicViewModel.setSleepTimerMinutes(it) },
                        onToggleHaptic = { musicViewModel.setHapticEnabled(it) },
                        onToggleSound = { musicViewModel.setSoundEnabled(it) },
                        onToggleBatterySaver = { musicViewModel.setBatterySaver(it) },
                        onToggleAutoSyncIcon = { musicViewModel.setAutoSyncIconEnabled(it) },
                        onApplyIcon = { musicViewModel.applyManualIcon(it) },
                        onResetDefaultIcon = { musicViewModel.resetToDefaultIcon() },
                        onCheckUpdates = { musicViewModel.checkForUpdates(true) },
                        onDownloadUpdate = { musicViewModel.openUpdateDownload(it) },
                        onOpenReleasesPage = { musicViewModel.openReleasesPage() }
                    )
                }

                selectedPlaylist != null -> {
                    PlaylistDetailScreen(
                        playlist = selectedPlaylist!!,
                        songs = selectedPlaylistSongs,
                        currentSong = currentSong,
                        isPlaying = isPlaying,
                        onBack = { musicViewModel.selectPlaylist(null) },
                        onPlaySong = { song, queueList -> musicViewModel.playSong(song, queueList) },
                        onPlayAll = { songs ->
                            songs.firstOrNull()?.let { musicViewModel.playSong(it, songs) }
                        },
                        onShufflePlay = { songs ->
                            val shuffled = songs.shuffled()
                            shuffled.firstOrNull()?.let { musicViewModel.playSong(it, shuffled) }
                        },
                        onRemoveSong = { playlistId, songId ->
                            musicViewModel.removeSongFromPlaylist(playlistId, songId)
                        }
                    )
                }

                else -> {
                    Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            MainTab.HOME -> {
                                HomeScreen(
                                    currentSong = currentSong,
                                    isPlaying = isPlaying,
                                    recentSongs = recentSongs,
                                    favoriteSongs = favoriteSongs,
                                    allSongs = allSongs,
                                    searchQuery = searchQuery,
                                    onSearchChange = { musicViewModel.setSearchQuery(it) },
                                    onPlaySong = { song, queueList -> musicViewModel.playSong(song, queueList) },
                                    onNavigateToThemes = { musicViewModel.setTab(MainTab.THEMES) },
                                    onNavigateToDownloads = { musicViewModel.setTab(MainTab.DOWNLOADS) },
                                    onOpenEqualizer = { isShowingEqualizer = true },
                                    onOpenSettings = { isShowingSettings = true },
                                    onPreviewTheme = { musicViewModel.previewTheme(it) }
                                )
                            }

                            MainTab.LIBRARY -> {
                                LibraryScreen(
                                    allSongs = allSongs,
                                    favoriteSongs = favoriteSongs,
                                    recentlyAddedSongs = allSongs,
                                    currentSong = currentSong,
                                    isPlaying = isPlaying,
                                    playlists = playlists,
                                    sortOption = librarySortOption,
                                    onSortChange = { musicViewModel.setLibrarySort(it) },
                                    onPlaySong = { song, queueList -> musicViewModel.playSong(song, queueList) },
                                    onToggleFavorite = { musicViewModel.toggleFavorite(it) },
                                    onAddSongToPlaylist = { plId, sId -> musicViewModel.addSongToPlaylist(plId, sId) },
                                    onDeleteSong = { musicViewModel.deleteSong(it) }
                                )
                            }

                            MainTab.PLAYLISTS -> {
                                PlaylistsScreen(
                                    playlists = playlists,
                                    favoriteSongs = favoriteSongs,
                                    onSelectPlaylist = { musicViewModel.selectPlaylist(it) },
                                    onCreatePlaylist = { name, desc, color ->
                                        musicViewModel.createPlaylist(name, desc, color)
                                    },
                                    onDeletePlaylist = { musicViewModel.deletePlaylist(it) },
                                    onDuplicatePlaylist = { musicViewModel.duplicatePlaylist(it) }
                                )
                            }

                            MainTab.THEMES -> {
                                AnimeThemesScreen(
                                    activeTheme = activeTheme,
                                    onSelectThemePreview = { musicViewModel.previewTheme(it) }
                                )
                            }

                            MainTab.DOWNLOADS -> {
                                DownloadsScreen(
                                    allSongs = allSongs,
                                    currentSong = currentSong,
                                    isPlaying = isPlaying,
                                    totalStorageBytes = totalStorageUsed ?: 0L,
                                    onImportAudioUris = { musicViewModel.importAudioUris(it) },
                                    onPlaySong = { song, queueList -> musicViewModel.playSong(song, queueList) },
                                    onDeleteSong = { musicViewModel.deleteSong(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Full Screen Player Sheet (Animated Overlay)
    FullScreenPlayerSheet(
        isOpen = isPlayerSheetOpen,
        currentSong = currentSong,
        isPlaying = isPlaying,
        currentPositionMs = currentPositionMs,
        durationMs = durationMs,
        repeatMode = repeatMode,
        isShuffle = isShuffle,
        volume = volume,
        spectrumData = spectrumData,
        queue = queue,
        onClose = { musicViewModel.closePlayerSheet() },
        onPlayPause = { musicViewModel.togglePlayPause() },
        onNext = { musicViewModel.playNext() },
        onPrevious = { musicViewModel.playPrevious() },
        onSeekTo = { musicViewModel.seekTo(it) },
        onToggleFavorite = { musicViewModel.toggleFavorite(it) },
        onToggleRepeat = { musicViewModel.toggleRepeat() },
        onToggleShuffle = { musicViewModel.toggleShuffle() },
        onVolumeChange = { musicViewModel.setVolume(it) },
        onOpenEqualizer = {
            musicViewModel.closePlayerSheet()
            isShowingEqualizer = true
        },
        onPlayQueueSong = { musicViewModel.playSong(it, queue) }
    )

    // Anime Theme Preview Dialog
    AnimeThemePreviewDialog(
        theme = themePreview,
        isCurrentlyActive = themePreview?.id == activeTheme.id,
        onApply = { anime ->
            musicViewModel.applyTheme(anime)
        },
        onDismiss = { musicViewModel.previewTheme(null) }
    )

    // Animated Theme & Icon Change Confirmation Dialog
    if (appliedThemeConfirmation != null) {
        val targetIconRes = DynamicIconManager.getIconOptionById(appliedThemeConfirmation!!.id).iconMipmapRes
        IconSwitchSuccessDialog(
            theme = appliedThemeConfirmation,
            previousIconRes = R.mipmap.ic_launcher,
            newIconRes = targetIconRes,
            onDismiss = { musicViewModel.dismissAppliedThemeConfirmation() }
        )
    }
}
