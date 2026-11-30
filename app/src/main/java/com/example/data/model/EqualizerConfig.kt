package com.example.data.model

enum class EqualizerPresetType(val displayName: String) {
    NORMAL("Normal"),
    ROCK("Rock"),
    POP("Pop"),
    HIP_HOP("Hip-Hop"),
    ELECTRONIC("Eletrônica"),
    CLASSICAL("Clássico"),
    JAZZ("Jazz"),
    VOCAL("Vocal"),
    BASS_BOOST("Bass Boost"),
    CUSTOM("Personalizado")
}

enum class ReverbMode(val displayName: String, val description: String) {
    ROOM("Room", "Reverberação de ambiente pequeno e íntimo"),
    STUDIO("Studio", "Reverberação suave, controlada e profissional"),
    HALL("Hall", "Ambiente amplo, acústico e profundo"),
    CATHEDRAL("Cathedral", "Reverberação longa, expansiva e sagrada"),
    PLATE("Plate", "Efeito vintage metálico e brilhante"),
    ARENA("Arena", "Sensação massiva de grande estádio"),
    VOCAL_REVERB("Vocal Reverb", "Destaque cristalino para vocais e melodias"),
    AMBIENT("Ambient", "Efeito atmosférico e espacial imersivo"),
    CUSTOM("Custom", "Configuração manual personalizada")
}

data class ReverbSettings(
    val isEnabled: Boolean = false,
    val mode: ReverbMode = ReverbMode.STUDIO,
    val wetDryMixPercent: Int = 35,       // 0 to 100%
    val decayTimeMs: Int = 1800,          // 100 to 10000 ms
    val roomSizePercent: Int = 60,        // 0 to 100%
    val preDelayMs: Int = 20,             // 0 to 200 ms
    val dampingPercent: Int = 45,         // 0 to 100%
    val diffusionPercent: Int = 75,       // 0 to 100%
    val stereoWidthPercent: Int = 85,     // 0 to 100%
    val isBypassedForComparison: Boolean = false
)

data class EqualizerBand(
    val index: Int,
    val centerFreqHz: Int,
    val label: String,
    val gainDb: Float = 0f // -12dB to +12dB
)

data class EqualizerSettings(
    val isEnabled: Boolean = true,
    val currentPreset: EqualizerPresetType = EqualizerPresetType.NORMAL,
    val bands: List<EqualizerBand> = listOf(
        EqualizerBand(0, 60, "60 Hz", 0f),
        EqualizerBand(1, 230, "230 Hz", 0f),
        EqualizerBand(2, 910, "910 Hz", 0f),
        EqualizerBand(3, 3600, "3.6 kHz", 0f),
        EqualizerBand(4, 14000, "14 kHz", 0f)
    ),
    val bassBoostStrength: Int = 300,      // 0 to 1000
    val virtualizerStrength: Int = 250,    // 0 to 1000 (3D Sound)
    val preAmpGainDb: Float = 0f,          // -6dB to +6dB
    val trebleGainDb: Float = 0f           // -6dB to +6dB
)

object PresetValues {
    fun getBandsForPreset(preset: EqualizerPresetType): List<Float> {
        return when (preset) {
            EqualizerPresetType.NORMAL -> listOf(0f, 0f, 0f, 0f, 0f)
            EqualizerPresetType.ROCK -> listOf(4.5f, 2.5f, -1.0f, 3.0f, 5.0f)
            EqualizerPresetType.POP -> listOf(-1.5f, 2.0f, 4.0f, 2.5f, -1.0f)
            EqualizerPresetType.HIP_HOP -> listOf(6.0f, 3.5f, 0f, 2.0f, 3.5f)
            EqualizerPresetType.ELECTRONIC -> listOf(5.5f, 2.0f, -1.5f, 2.5f, 4.5f)
            EqualizerPresetType.CLASSICAL -> listOf(3.5f, 2.5f, -1.0f, 2.5f, 3.0f)
            EqualizerPresetType.JAZZ -> listOf(3.0f, 1.5f, 1.0f, 2.0f, 3.5f)
            EqualizerPresetType.VOCAL -> listOf(-2.0f, 2.0f, 5.0f, 3.5f, 0.5f)
            EqualizerPresetType.BASS_BOOST -> listOf(8.0f, 5.0f, 1.0f, 0f, 0f)
            EqualizerPresetType.CUSTOM -> listOf(0f, 0f, 0f, 0f, 0f)
        }
    }

    fun getReverbPreset(mode: ReverbMode): ReverbSettings {
        return when (mode) {
            ReverbMode.ROOM -> ReverbSettings(
                isEnabled = true,
                mode = mode,
                wetDryMixPercent = 25,
                decayTimeMs = 800,
                roomSizePercent = 30,
                preDelayMs = 10,
                dampingPercent = 60,
                diffusionPercent = 50,
                stereoWidthPercent = 60
            )
            ReverbMode.STUDIO -> ReverbSettings(
                isEnabled = true,
                mode = mode,
                wetDryMixPercent = 35,
                decayTimeMs = 1400,
                roomSizePercent = 45,
                preDelayMs = 15,
                dampingPercent = 50,
                diffusionPercent = 70,
                stereoWidthPercent = 75
            )
            ReverbMode.HALL -> ReverbSettings(
                isEnabled = true,
                mode = mode,
                wetDryMixPercent = 45,
                decayTimeMs = 2800,
                roomSizePercent = 75,
                preDelayMs = 30,
                dampingPercent = 40,
                diffusionPercent = 80,
                stereoWidthPercent = 90
            )
            ReverbMode.CATHEDRAL -> ReverbSettings(
                isEnabled = true,
                mode = mode,
                wetDryMixPercent = 55,
                decayTimeMs = 4500,
                roomSizePercent = 95,
                preDelayMs = 50,
                dampingPercent = 30,
                diffusionPercent = 90,
                stereoWidthPercent = 100
            )
            ReverbMode.PLATE -> ReverbSettings(
                isEnabled = true,
                mode = mode,
                wetDryMixPercent = 40,
                decayTimeMs = 2200,
                roomSizePercent = 60,
                preDelayMs = 8,
                dampingPercent = 20,
                diffusionPercent = 95,
                stereoWidthPercent = 80
            )
            ReverbMode.ARENA -> ReverbSettings(
                isEnabled = true,
                mode = mode,
                wetDryMixPercent = 50,
                decayTimeMs = 3800,
                roomSizePercent = 90,
                preDelayMs = 40,
                dampingPercent = 35,
                diffusionPercent = 85,
                stereoWidthPercent = 95
            )
            ReverbMode.VOCAL_REVERB -> ReverbSettings(
                isEnabled = true,
                mode = mode,
                wetDryMixPercent = 30,
                decayTimeMs = 1600,
                roomSizePercent = 50,
                preDelayMs = 25,
                dampingPercent = 45,
                diffusionPercent = 75,
                stereoWidthPercent = 85
            )
            ReverbMode.AMBIENT -> ReverbSettings(
                isEnabled = true,
                mode = mode,
                wetDryMixPercent = 60,
                decayTimeMs = 5000,
                roomSizePercent = 100,
                preDelayMs = 60,
                dampingPercent = 25,
                diffusionPercent = 90,
                stereoWidthPercent = 100
            )
            ReverbMode.CUSTOM -> ReverbSettings(
                isEnabled = true,
                mode = mode,
                wetDryMixPercent = 35,
                decayTimeMs = 1800,
                roomSizePercent = 60,
                preDelayMs = 20,
                dampingPercent = 45,
                diffusionPercent = 75,
                stereoWidthPercent = 85
            )
        }
    }
}
