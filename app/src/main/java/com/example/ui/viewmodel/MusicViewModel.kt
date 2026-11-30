package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AnimationIntensity
import com.example.audio.AudioPlayerEngine
import com.example.audio.HapticSoundController
import com.example.audio.RepeatMode
import com.example.data.model.AnimeTheme
import com.example.data.model.AnimeThemePresets
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.data.repository.MusicRepository
import com.example.data.update.AppUpdateManager
import com.example.data.update.UpdateInfo
import com.example.util.DynamicIconManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    LIBRARY,
    PLAYLISTS,
    THEMES,
    DOWNLOADS
}

enum class LibrarySortOption(val displayName: String) {
    TITLE("Nome"),
    ARTIST("Artista"),
    DURATION("Duração"),
    DATE_ADDED("Data de adição")
}

class MusicViewModel(
    private val repository: MusicRepository,
    val playerEngine: AudioPlayerEngine,
    val hapticSoundController: HapticSoundController,
    private val context: Context
) : ViewModel() {

    val allSongs: StateFlow<List<Song>> = repository.allSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteSongs: StateFlow<List<Song>> = repository.favoriteSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyAddedSongs: StateFlow<List<Song>> = repository.recentlyAddedSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayedSongs: StateFlow<List<Song>> = repository.recentlyPlayedSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPlaylists: StateFlow<List<Playlist>> = repository.allPlaylists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalStorageUsed: StateFlow<Long?> = repository.totalStorageUsed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    // Current Navigation and UI States
    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _isPlayerSheetOpen = MutableStateFlow(false)
    val isPlayerSheetOpen: StateFlow<Boolean> = _isPlayerSheetOpen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _librarySortOption = MutableStateFlow(LibrarySortOption.TITLE)
    val librarySortOption: StateFlow<LibrarySortOption> = _librarySortOption.asStateFlow()

    // Active Anime Theme (defaults to The Boxer - Yu)
    private val _activeTheme = MutableStateFlow(AnimeThemePresets.BOXER_YU)
    val activeTheme: StateFlow<AnimeTheme> = _activeTheme.asStateFlow()

    // Theme Preview state for the preview dialog
    private val _themePreview = MutableStateFlow<AnimeTheme?>(null)
    val themePreview: StateFlow<AnimeTheme?> = _themePreview.asStateFlow()

    // Dynamic App Icon states
    private val _activeIconId = MutableStateFlow(DynamicIconManager.getCurrentActiveIconId(context))
    val activeIconId: StateFlow<String> = _activeIconId.asStateFlow()

    private val _isAutoSyncIconEnabled = MutableStateFlow(DynamicIconManager.isAutoSyncEnabled(context))
    val isAutoSyncIconEnabled: StateFlow<Boolean> = _isAutoSyncIconEnabled.asStateFlow()

    // Confirmation dialog trigger after applying theme/icon
    private val _appliedThemeConfirmation = MutableStateFlow<AnimeTheme?>(null)
    val appliedThemeConfirmation: StateFlow<AnimeTheme?> = _appliedThemeConfirmation.asStateFlow()

    // App Update states
    private val _updateInfo = MutableStateFlow<UpdateInfo?>(null)
    val updateInfo: StateFlow<UpdateInfo?> = _updateInfo.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    // Selected Playlist for detail view
    private val _selectedPlaylist = MutableStateFlow<Playlist?>(null)
    val selectedPlaylist: StateFlow<Playlist?> = _selectedPlaylist.asStateFlow()

    val selectedPlaylistSongs: StateFlow<List<Song>> = _selectedPlaylist
        .flatMapLatest { playlist ->
            if (playlist != null) {
                if (playlist.isSystem) repository.favoriteSongs
                else repository.getSongsForPlaylist(playlist.id)
            } else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Player Engine delegations
    val currentSong: StateFlow<Song?> = playerEngine.currentSong
    val isPlaying: StateFlow<Boolean> = playerEngine.isPlaying
    val currentPositionMs: StateFlow<Long> = playerEngine.currentPositionMs
    val durationMs: StateFlow<Long> = playerEngine.durationMs
    val queue: StateFlow<List<Song>> = playerEngine.queue
    val repeatMode: StateFlow<RepeatMode> = playerEngine.repeatMode
    val isShuffle: StateFlow<Boolean> = playerEngine.isShuffle
    val volume: StateFlow<Float> = playerEngine.volume
    val spectrumData: StateFlow<List<Float>> = playerEngine.spectrumData
    val sleepTimerSeconds: StateFlow<Int?> = playerEngine.sleepTimerSeconds

    // Animation & Feedback
    val animationIntensity: StateFlow<AnimationIntensity> = hapticSoundController.animationIntensity
    val hapticEnabled: StateFlow<Boolean> = hapticSoundController.hapticEnabled
    val soundEnabled: StateFlow<Boolean> = hapticSoundController.soundEnabled
    val batterySaverEnabled: StateFlow<Boolean> = hapticSoundController.batterySaverEnabled

    init {
        // Initial silent check for updates in background
        checkForUpdates(forceRefresh = false)
    }

    fun setTab(tab: MainTab) {
        hapticSoundController.tick()
        _currentTab.value = tab
    }

    fun openPlayerSheet() {
        hapticSoundController.click()
        _isPlayerSheetOpen.value = true
    }

    fun closePlayerSheet() {
        hapticSoundController.tick()
        _isPlayerSheetOpen.value = false
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setLibrarySort(sort: LibrarySortOption) {
        hapticSoundController.tick()
        _librarySortOption.value = sort
    }

    fun playSong(song: Song, queue: List<Song> = emptyList()) {
        hapticSoundController.click()
        playerEngine.playSong(song, queue)
        viewModelScope.launch {
            repository.recordPlay(song.id)
        }
    }

    fun togglePlayPause() {
        hapticSoundController.click()
        playerEngine.togglePlayPause()
    }

    fun playNext() {
        hapticSoundController.tick()
        playerEngine.playNext()
    }

    fun playPrevious() {
        hapticSoundController.tick()
        playerEngine.playPrevious()
    }

    fun seekTo(positionMs: Long) {
        playerEngine.seekTo(positionMs)
    }

    fun toggleFavorite(song: Song) {
        hapticSoundController.heavyPulse()
        viewModelScope.launch {
            repository.toggleFavorite(song)
        }
    }

    fun toggleRepeat() {
        hapticSoundController.tick()
        playerEngine.toggleRepeatMode()
    }

    fun toggleShuffle() {
        hapticSoundController.tick()
        playerEngine.toggleShuffle()
    }

    fun setVolume(vol: Float) {
        playerEngine.setVolume(vol)
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        hapticSoundController.click()
        playerEngine.setSleepTimerMinutes(minutes)
    }

    fun previewTheme(theme: AnimeTheme?) {
        hapticSoundController.tick()
        _themePreview.value = theme
    }

    fun applyTheme(theme: AnimeTheme) {
        hapticSoundController.heavyPulse()
        _activeTheme.value = theme
        _themePreview.value = null

        // If auto-sync is enabled, update app launcher icon dynamically
        if (_isAutoSyncIconEnabled.value) {
            val success = DynamicIconManager.applyAppIcon(context, theme.id)
            if (success) {
                _activeIconId.value = theme.id
            }
        }

        // Trigger confirmation animation modal
        _appliedThemeConfirmation.value = theme
    }

    fun dismissAppliedThemeConfirmation() {
        _appliedThemeConfirmation.value = null
    }

    fun setAutoSyncIconEnabled(enabled: Boolean) {
        _isAutoSyncIconEnabled.value = enabled
        DynamicIconManager.setAutoSyncEnabled(context, enabled)
    }

    fun applyManualIcon(iconId: String) {
        hapticSoundController.heavyPulse()
        val success = DynamicIconManager.applyAppIcon(context, iconId)
        if (success) {
            _activeIconId.value = iconId
            val themeForIcon = AnimeThemePresets.ALL_THEMES.find { it.id == iconId } ?: _activeTheme.value
            _appliedThemeConfirmation.value = themeForIcon
        }
    }

    fun resetToDefaultIcon() {
        hapticSoundController.click()
        val success = DynamicIconManager.applyAppIcon(context, "default")
        if (success) {
            _activeIconId.value = "default"
        }
    }

    fun checkForUpdates(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            val info = AppUpdateManager.checkForUpdates(forceRefresh)
            _updateInfo.value = info
            _isCheckingUpdate.value = false
        }
    }

    fun openUpdateDownload(url: String) {
        AppUpdateManager.openDownloadPage(context, url)
    }

    fun openReleasesPage() {
        AppUpdateManager.openDownloadPage(context, AppUpdateManager.RELEASES_PAGE_URL)
    }

    fun selectPlaylist(playlist: Playlist?) {
        hapticSoundController.tick()
        _selectedPlaylist.value = playlist
    }

    fun createPlaylist(name: String, description: String, colorHex: String) {
        hapticSoundController.click()
        viewModelScope.launch {
            repository.createPlaylist(name, description, colorHex)
        }
    }

    fun duplicatePlaylist(playlist: Playlist) {
        hapticSoundController.click()
        viewModelScope.launch {
            val songs = selectedPlaylistSongs.value
            repository.duplicatePlaylist(playlist, songs)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        hapticSoundController.click()
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
            if (_selectedPlaylist.value?.id == playlistId) {
                _selectedPlaylist.value = null
            }
        }
    }

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        hapticSoundController.click()
        viewModelScope.launch {
            repository.addSongToPlaylist(playlistId, songId)
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        hapticSoundController.tick()
        viewModelScope.launch {
            repository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun deleteSong(song: Song) {
        hapticSoundController.tick()
        viewModelScope.launch {
            repository.deleteSong(song)
        }
    }

    fun importAudioUris(uris: List<Uri>) {
        hapticSoundController.heavyPulse()
        viewModelScope.launch {
            repository.importAudioUris(uris)
        }
    }

    fun setHapticEnabled(enabled: Boolean) = hapticSoundController.setHapticEnabled(enabled)
    fun setSoundEnabled(enabled: Boolean) = hapticSoundController.setSoundEnabled(enabled)
    fun setBatterySaver(enabled: Boolean) = hapticSoundController.setBatterySaver(enabled)
    fun setAnimationIntensity(intensity: AnimationIntensity) = hapticSoundController.setAnimationIntensity(intensity)

    override fun onCleared() {
        super.onCleared()
        playerEngine.release()
    }
}
