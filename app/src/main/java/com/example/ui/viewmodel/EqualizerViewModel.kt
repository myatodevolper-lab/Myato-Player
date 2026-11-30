package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.audio.AudioEffectsManager
import com.example.audio.AudioPlayerEngine
import com.example.audio.HapticSoundController
import com.example.data.model.EqualizerPresetType
import com.example.data.model.EqualizerSettings
import com.example.data.model.ReverbMode
import com.example.data.model.ReverbSettings
import kotlinx.coroutines.flow.StateFlow

class EqualizerViewModel(
    private val effectsManager: AudioEffectsManager,
    private val playerEngine: AudioPlayerEngine,
    private val hapticSoundController: HapticSoundController
) : ViewModel() {

    val equalizerSettings: StateFlow<EqualizerSettings> = effectsManager.equalizerSettings
    val reverbSettings: StateFlow<ReverbSettings> = effectsManager.reverbSettings
    val isBypassed: StateFlow<Boolean> = effectsManager.isBypassed
    val spectrumData: StateFlow<List<Float>> = playerEngine.spectrumData
    val isPlaying: StateFlow<Boolean> = playerEngine.isPlaying

    fun setEqualizerEnabled(enabled: Boolean) {
        hapticSoundController.click()
        effectsManager.setEqualizerEnabled(enabled)
    }

    fun setReverbEnabled(enabled: Boolean) {
        hapticSoundController.click()
        effectsManager.setReverbEnabled(enabled)
    }

    fun applyPreset(presetType: EqualizerPresetType) {
        hapticSoundController.tick()
        effectsManager.applyPreset(presetType)
    }

    fun setBandGain(bandIndex: Int, gainDb: Float) {
        effectsManager.setBandGain(bandIndex, gainDb)
    }

    fun setBassBoost(strength: Int) {
        effectsManager.setBassBoost(strength)
    }

    fun setVirtualizer(strength: Int) {
        effectsManager.setVirtualizer(strength)
    }

    fun setPreAmpGain(gainDb: Float) {
        effectsManager.setPreAmpGain(gainDb)
    }

    fun setReverbMode(mode: ReverbMode) {
        hapticSoundController.click()
        effectsManager.setReverbMode(mode)
    }

    fun updateReverb(
        wetDryMix: Int? = null,
        decayTime: Int? = null,
        roomSize: Int? = null,
        preDelay: Int? = null,
        damping: Int? = null,
        diffusion: Int? = null,
        stereoWidth: Int? = null
    ) {
        effectsManager.updateReverbSettings(
            wetDryMix = wetDryMix,
            decayTime = decayTime,
            roomSize = roomSize,
            preDelay = preDelay,
            damping = damping,
            diffusion = diffusion,
            stereoWidth = stereoWidth
        )
    }

    fun toggleBypassComparison() {
        hapticSoundController.heavyPulse()
        effectsManager.toggleBypassComparison()
    }

    fun resetToDefaults() {
        hapticSoundController.click()
        effectsManager.resetToDefaults()
    }
}
