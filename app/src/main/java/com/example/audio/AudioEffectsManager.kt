package com.example.audio

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import android.media.audiofx.Virtualizer
import android.util.Log
import com.example.data.model.EqualizerPresetType
import com.example.data.model.EqualizerSettings
import com.example.data.model.PresetValues
import com.example.data.model.ReverbMode
import com.example.data.model.ReverbSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

class AudioEffectsManager {
    private val TAG = "AudioEffectsManager"

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var presetReverb: PresetReverb? = null

    private var currentAudioSessionId: Int = 0

    private val _equalizerSettings = MutableStateFlow(EqualizerSettings())
    val equalizerSettings: StateFlow<EqualizerSettings> = _equalizerSettings.asStateFlow()

    private val _reverbSettings = MutableStateFlow(PresetValues.getReverbPreset(ReverbMode.STUDIO))
    val reverbSettings: StateFlow<ReverbSettings> = _reverbSettings.asStateFlow()

    private val _isBypassed = MutableStateFlow(false)
    val isBypassed: StateFlow<Boolean> = _isBypassed.asStateFlow()

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId == 0) return
        currentAudioSessionId = audioSessionId
        releaseEffects()

        try {
            // 1. Equalizer setup
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = _equalizerSettings.value.isEnabled && !_isBypassed.value
            }
            applyEqualizerSettingsToHardware()

            // 2. BassBoost setup
            bassBoost = BassBoost(0, audioSessionId).apply {
                if (strengthSupported) {
                    val targetStrength = if (!_isBypassed.value && _equalizerSettings.value.isEnabled) {
                        _equalizerSettings.value.bassBoostStrength.toShort()
                    } else 0
                    setStrength(targetStrength)
                    enabled = targetStrength > 0
                }
            }

            // 3. 3D Audio Virtualizer setup
            virtualizer = Virtualizer(0, audioSessionId).apply {
                if (strengthSupported) {
                    val targetStrength = if (!_isBypassed.value && _equalizerSettings.value.isEnabled) {
                        _equalizerSettings.value.virtualizerStrength.toShort()
                    } else 0
                    setStrength(targetStrength)
                    enabled = targetStrength > 0
                }
            }

            // 4. Reverb setup
            presetReverb = PresetReverb(0, audioSessionId).apply {
                applyReverbSettingsToHardware()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed initializing audio effects on session $audioSessionId", e)
        }
    }

    fun releaseEffects() {
        try {
            equalizer?.release()
            bassBoost?.release()
            virtualizer?.release()
            presetReverb?.release()
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing audio effects", e)
        } finally {
            equalizer = null
            bassBoost = null
            virtualizer = null
            presetReverb = null
        }
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        _equalizerSettings.value = _equalizerSettings.value.copy(isEnabled = enabled)
        updateHardwareActiveStates()
    }

    fun setReverbEnabled(enabled: Boolean) {
        _reverbSettings.value = _reverbSettings.value.copy(isEnabled = enabled)
        updateHardwareActiveStates()
    }

    fun toggleBypassComparison() {
        val newBypass = !_isBypassed.value
        _isBypassed.value = newBypass
        updateHardwareActiveStates()
    }

    private fun updateHardwareActiveStates() {
        val bypassed = _isBypassed.value
        try {
            equalizer?.enabled = _equalizerSettings.value.isEnabled && !bypassed
            if (equalizer?.enabled == true) {
                applyEqualizerSettingsToHardware()
            }

            bassBoost?.enabled = _equalizerSettings.value.isEnabled && !bypassed &&
                    _equalizerSettings.value.bassBoostStrength > 0
            if (bassBoost?.enabled == true) {
                bassBoost?.setStrength(_equalizerSettings.value.bassBoostStrength.toShort())
            }

            virtualizer?.enabled = _equalizerSettings.value.isEnabled && !bypassed &&
                    _equalizerSettings.value.virtualizerStrength > 0
            if (virtualizer?.enabled == true) {
                virtualizer?.setStrength(_equalizerSettings.value.virtualizerStrength.toShort())
            }

            presetReverb?.enabled = _reverbSettings.value.isEnabled && !bypassed
            if (presetReverb?.enabled == true) {
                applyReverbSettingsToHardware()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating hardware effect states", e)
        }
    }

    fun applyPreset(presetType: EqualizerPresetType) {
        val gains = PresetValues.getBandsForPreset(presetType)
        val currentBands = _equalizerSettings.value.bands.mapIndexed { idx, band ->
            band.copy(gainDb = gains.getOrElse(idx) { 0f })
        }
        _equalizerSettings.value = _equalizerSettings.value.copy(
            currentPreset = presetType,
            bands = currentBands
        )
        applyEqualizerSettingsToHardware()
    }

    fun setBandGain(bandIndex: Int, gainDb: Float) {
        val clampedGain = gainDb.coerceIn(-12f, 12f)
        val updatedBands = _equalizerSettings.value.bands.map { band ->
            if (band.index == bandIndex) band.copy(gainDb = clampedGain) else band
        }
        _equalizerSettings.value = _equalizerSettings.value.copy(
            currentPreset = EqualizerPresetType.CUSTOM,
            bands = updatedBands
        )
        applyEqualizerSettingsToHardware()
    }

    fun setBassBoost(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        _equalizerSettings.value = _equalizerSettings.value.copy(bassBoostStrength = clamped)
        try {
            bassBoost?.let {
                if (it.strengthSupported && !_isBypassed.value && _equalizerSettings.value.isEnabled) {
                    it.setStrength(clamped.toShort())
                    it.enabled = clamped > 0
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting bass boost", e)
        }
    }

    fun setVirtualizer(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        _equalizerSettings.value = _equalizerSettings.value.copy(virtualizerStrength = clamped)
        try {
            virtualizer?.let {
                if (it.strengthSupported && !_isBypassed.value && _equalizerSettings.value.isEnabled) {
                    it.setStrength(clamped.toShort())
                    it.enabled = clamped > 0
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting virtualizer", e)
        }
    }

    fun setPreAmpGain(gainDb: Float) {
        _equalizerSettings.value = _equalizerSettings.value.copy(preAmpGainDb = gainDb.coerceIn(-6f, 6f))
        applyEqualizerSettingsToHardware()
    }

    fun setReverbMode(mode: ReverbMode) {
        val newSettings = PresetValues.getReverbPreset(mode)
        _reverbSettings.value = newSettings
        applyReverbSettingsToHardware()
    }

    fun updateReverbSettings(
        wetDryMix: Int? = null,
        decayTime: Int? = null,
        roomSize: Int? = null,
        preDelay: Int? = null,
        damping: Int? = null,
        diffusion: Int? = null,
        stereoWidth: Int? = null
    ) {
        val current = _reverbSettings.value
        _reverbSettings.value = current.copy(
            mode = ReverbMode.CUSTOM,
            wetDryMixPercent = wetDryMix?.coerceIn(0, 100) ?: current.wetDryMixPercent,
            decayTimeMs = decayTime?.coerceIn(100, 10000) ?: current.decayTimeMs,
            roomSizePercent = roomSize?.coerceIn(0, 100) ?: current.roomSizePercent,
            preDelayMs = preDelay?.coerceIn(0, 200) ?: current.preDelayMs,
            dampingPercent = damping?.coerceIn(0, 100) ?: current.dampingPercent,
            diffusionPercent = diffusion?.coerceIn(0, 100) ?: current.diffusionPercent,
            stereoWidthPercent = stereoWidth?.coerceIn(0, 100) ?: current.stereoWidthPercent
        )
        applyReverbSettingsToHardware()
    }

    fun resetToDefaults() {
        applyPreset(EqualizerPresetType.NORMAL)
        setBassBoost(300)
        setVirtualizer(250)
        setPreAmpGain(0f)
        setReverbMode(ReverbMode.STUDIO)
    }

    private fun applyEqualizerSettingsToHardware() {
        val eq = equalizer ?: return
        if (_isBypassed.value || !_equalizerSettings.value.isEnabled) return

        try {
            val numBands = eq.numberOfBands.toInt()
            val minEqLevel = eq.bandLevelRange[0] // e.g. -1500 mB
            val maxEqLevel = eq.bandLevelRange[1] // e.g. +1500 mB

            val preAmp = _equalizerSettings.value.preAmpGainDb

            for (i in 0 until numBands) {
                val bandConfig = _equalizerSettings.value.bands.getOrNull(i)
                val targetDb = (bandConfig?.gainDb ?: 0f) + preAmp
                // Convert dB to millibels (1 dB = 100 mB) with clipping safety
                val targetMb = (targetDb * 100f).roundToInt()
                    .coerceIn(minEqLevel.toInt(), maxEqLevel.toInt())
                    .toShort()
                eq.setBandLevel(i.toShort(), targetMb)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error applying band levels to hardware", e)
        }
    }

    private fun applyReverbSettingsToHardware() {
        val rev = presetReverb ?: return
        if (_isBypassed.value || !_reverbSettings.value.isEnabled) {
            rev.enabled = false
            return
        }

        try {
            rev.enabled = true
            val hardwarePreset = when (_reverbSettings.value.mode) {
                ReverbMode.ROOM -> PresetReverb.PRESET_SMALLROOM
                ReverbMode.STUDIO -> PresetReverb.PRESET_MEDIUMROOM
                ReverbMode.HALL -> PresetReverb.PRESET_LARGEROOM
                ReverbMode.CATHEDRAL -> PresetReverb.PRESET_LARGEHALL
                ReverbMode.PLATE -> PresetReverb.PRESET_MEDIUMHALL
                ReverbMode.ARENA -> PresetReverb.PRESET_LARGEHALL
                ReverbMode.VOCAL_REVERB -> PresetReverb.PRESET_MEDIUMROOM
                ReverbMode.AMBIENT -> PresetReverb.PRESET_LARGEROOM
                ReverbMode.CUSTOM -> {
                    when {
                        _reverbSettings.value.roomSizePercent > 80 -> PresetReverb.PRESET_LARGEHALL
                        _reverbSettings.value.roomSizePercent > 50 -> PresetReverb.PRESET_LARGEROOM
                        _reverbSettings.value.roomSizePercent > 30 -> PresetReverb.PRESET_MEDIUMROOM
                        else -> PresetReverb.PRESET_SMALLROOM
                    }
                }
            }
            rev.preset = hardwarePreset
        } catch (e: Exception) {
            Log.e(TAG, "Error applying reverb preset to hardware", e)
        }
    }
}
