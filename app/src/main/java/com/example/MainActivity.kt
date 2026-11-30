package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.audio.AudioEffectsManager
import com.example.audio.AudioPlayerEngine
import com.example.audio.HapticSoundController
import com.example.data.db.AppDatabase
import com.example.data.repository.MusicRepository
import com.example.ui.MainScreen
import com.example.ui.theme.MyatoMusicTheme
import com.example.ui.viewmodel.EqualizerViewModel
import com.example.ui.viewmodel.MusicViewModel

class MainActivity : ComponentActivity() {

    private lateinit var audioPlayerEngine: AudioPlayerEngine
    private lateinit var audioEffectsManager: AudioEffectsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize local Room database and repositories
        val database = AppDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = MusicRepository(
            songDao = database.songDao(),
            playlistDao = database.playlistDao(),
            context = applicationContext
        )

        // 2. Initialize real audio engine and effects
        audioEffectsManager = AudioEffectsManager()
        val hapticSoundController = HapticSoundController(applicationContext)
        audioPlayerEngine = AudioPlayerEngine(
            context = applicationContext,
            scope = lifecycleScope,
            effectsManager = audioEffectsManager
        )

        // 3. Initialize ViewModels
        val musicViewModel = MusicViewModel(
            repository = repository,
            playerEngine = audioPlayerEngine,
            hapticSoundController = hapticSoundController,
            context = applicationContext
        )
        val equalizerViewModel = EqualizerViewModel(
            effectsManager = audioEffectsManager,
            playerEngine = audioPlayerEngine,
            hapticSoundController = hapticSoundController
        )

        setContent {
            val activeTheme by musicViewModel.activeTheme.collectAsState()

            MyatoMusicTheme(animeTheme = activeTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = activeTheme.backgroundColor
                ) {
                    MainScreen(
                        musicViewModel = musicViewModel,
                        equalizerViewModel = equalizerViewModel
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::audioPlayerEngine.isInitialized) {
            audioPlayerEngine.release()
        }
    }
}
