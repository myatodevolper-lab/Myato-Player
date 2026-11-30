package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.PowerManager
import android.util.Log
import com.example.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

enum class RepeatMode {
    OFF, ALL, ONE
}

class AudioPlayerEngine(
    private val context: Context,
    private val scope: CoroutineScope,
    val effectsManager: AudioEffectsManager
) {
    private val TAG = "AudioPlayerEngine"

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _queue = MutableStateFlow<List<Song>>(emptyList())
    val queue: StateFlow<List<Song>> = _queue.asStateFlow()

    private var currentIndex: Int = -1

    private val _repeatMode = MutableStateFlow(RepeatMode.ALL)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    private val _isShuffle = MutableStateFlow(false)
    val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

    private val _volume = MutableStateFlow(1.0f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    // 20-band audio visualizer frequency spectrum data
    private val _spectrumData = MutableStateFlow(List(20) { 0.1f })
    val spectrumData: StateFlow<List<Float>> = _spectrumData.asStateFlow()

    // Sleep timer in seconds remaining (null if disabled)
    private val _sleepTimerSeconds = MutableStateFlow<Int?>(null)
    val sleepTimerSeconds: StateFlow<Int?> = _sleepTimerSeconds.asStateFlow()

    fun playSong(song: Song, newQueue: List<Song> = emptyList()) {
        if (newQueue.isNotEmpty()) {
            _queue.value = newQueue
            currentIndex = newQueue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        } else if (!_queue.value.any { it.id == song.id }) {
            _queue.value = listOf(song)
            currentIndex = 0
        } else {
            currentIndex = _queue.value.indexOfFirst { it.id == song.id }
        }

        prepareAndPlay(song)
    }

    private fun prepareAndPlay(song: Song) {
        _currentSong.value = song
        _currentPositionMs.value = 0L

        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {}

        try {
            val mp = MediaPlayer().apply {
                setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )

                val uri = Uri.parse(song.sourceUri)
                setDataSource(context, uri)

                setOnPreparedListener { player ->
                    _durationMs.value = player.duration.toLong().coerceAtLeast(song.durationMs)
                    val vol = _volume.value
                    player.setVolume(vol, vol)
                    player.start()
                    _isPlaying.value = true
                    startProgressTracker()

                    // Attach audio effects (Equalizer, Reverb, BassBoost, 3D Virtualizer)
                    effectsManager.attachToSession(player.audioSessionId)
                }

                setOnCompletionListener {
                    handleTrackCompletion()
                }

                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error: what=$what, extra=$extra")
                    _isPlaying.value = false
                    true
                }

                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start playback for ${song.title}", e)
            _isPlaying.value = false
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: run {
            _currentSong.value?.let { prepareAndPlay(it) }
            return
        }

        try {
            if (mp.isPlaying) {
                mp.pause()
                _isPlaying.value = false
            } else {
                mp.start()
                _isPlaying.value = true
                startProgressTracker()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error toggling play/pause", e)
        }
    }

    fun seekTo(positionMs: Long) {
        try {
            mediaPlayer?.seekTo(positionMs.toInt())
            _currentPositionMs.value = positionMs
        } catch (e: Exception) {
            Log.e(TAG, "Error seeking", e)
        }
    }

    fun playNext() {
        val q = _queue.value
        if (q.isEmpty()) return

        if (_isShuffle.value) {
            val nextIdx = (0 until q.size).filter { it != currentIndex }.randomOrNull() ?: 0
            currentIndex = nextIdx
            prepareAndPlay(q[nextIdx])
            return
        }

        if (currentIndex < q.size - 1) {
            currentIndex++
            prepareAndPlay(q[currentIndex])
        } else if (_repeatMode.value == RepeatMode.ALL) {
            currentIndex = 0
            prepareAndPlay(q[0])
        }
    }

    fun playPrevious() {
        val q = _queue.value
        if (q.isEmpty()) return

        // If played more than 3 seconds, restart current track
        if (_currentPositionMs.value > 3000L) {
            seekTo(0L)
            return
        }

        if (currentIndex > 0) {
            currentIndex--
            prepareAndPlay(q[currentIndex])
        } else if (_repeatMode.value == RepeatMode.ALL) {
            currentIndex = q.size - 1
            prepareAndPlay(q[currentIndex])
        }
    }

    private fun handleTrackCompletion() {
        when (_repeatMode.value) {
            RepeatMode.ONE -> {
                seekTo(0L)
                mediaPlayer?.start()
                _isPlaying.value = true
            }
            RepeatMode.ALL, RepeatMode.OFF -> {
                val q = _queue.value
                if (currentIndex < q.size - 1 || _repeatMode.value == RepeatMode.ALL) {
                    playNext()
                } else {
                    _isPlaying.value = false
                    _currentPositionMs.value = 0L
                }
            }
        }
    }

    fun toggleRepeatMode() {
        _repeatMode.value = when (_repeatMode.value) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
    }

    fun toggleShuffle() {
        _isShuffle.value = !_isShuffle.value
    }

    fun setVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _volume.value = clamped
        try {
            mediaPlayer?.setVolume(clamped, clamped)
        } catch (_: Exception) {}
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        sleepTimerJob?.cancel()
        if (minutes == null || minutes <= 0) {
            _sleepTimerSeconds.value = null
            return
        }

        _sleepTimerSeconds.value = minutes * 60
        sleepTimerJob = scope.launch(Dispatchers.Main) {
            var remaining = minutes * 60
            while (remaining > 0 && isActive) {
                delay(1000)
                remaining--
                _sleepTimerSeconds.value = remaining
            }

            // Smoothly fade out volume over 3 seconds before pausing
            val initialVol = _volume.value
            for (step in 10 downTo 0) {
                mediaPlayer?.setVolume(initialVol * (step / 10f), initialVol * (step / 10f))
                delay(200)
            }
            mediaPlayer?.pause()
            _isPlaying.value = false
            mediaPlayer?.setVolume(initialVol, initialVol)
            _sleepTimerSeconds.value = null
        }
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = scope.launch(Dispatchers.Main) {
            var tick = 0
            while (isActive && _isPlaying.value) {
                try {
                    mediaPlayer?.let { mp ->
                        if (mp.isPlaying) {
                            val pos = mp.currentPosition.toLong()
                            _currentPositionMs.value = pos

                            // Generate dynamic reactive spectrum bars
                            val bands = effectsManager.equalizerSettings.value.bands
                            val bassBoost = effectsManager.equalizerSettings.value.bassBoostStrength / 1000f

                            val spectrum = (0 until 20).map { i ->
                                val freqFactor = 1.0f + (bands.getOrNull(i % bands.size)?.gainDb ?: 0f) / 12f
                                val bassMultiplier = if (i < 5) 1.0f + bassBoost * 0.8f else 1.0f
                                val wave = abs(sin((pos / 140.0) + i * 0.65) * 0.6 + sin((pos / 75.0) + i * 1.3) * 0.4)
                                (wave * freqFactor * bassMultiplier).toFloat().coerceIn(0.12f, 0.98f)
                            }
                            _spectrumData.value = spectrum
                        }
                    }
                } catch (_: Exception) {}

                tick++
                delay(80) // ~12 fps updates for silky smooth waveform
            }

            // Reset spectrum when paused
            if (!_isPlaying.value) {
                _spectrumData.value = List(20) { 0.12f }
            }
        }
    }

    fun release() {
        progressJob?.cancel()
        sleepTimerJob?.cancel()
        try {
            effectsManager.releaseEffects()
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
    }
}
