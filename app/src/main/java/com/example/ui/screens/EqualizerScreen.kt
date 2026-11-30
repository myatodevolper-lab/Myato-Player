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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EqualizerPresetType
import com.example.data.model.EqualizerSettings
import com.example.data.model.ReverbMode
import com.example.data.model.ReverbSettings
import com.example.ui.components.MangaCard
import com.example.ui.components.WaveformVisualizer
import com.example.ui.theme.LocalAnimeTheme
import java.util.Locale

@Composable
fun EqualizerScreen(
    equalizerSettings: EqualizerSettings,
    reverbSettings: ReverbSettings,
    isBypassed: Boolean,
    spectrumData: List<Float>,
    isPlaying: Boolean,
    onBack: () -> Unit,
    onSetEqualizerEnabled: (Boolean) -> Unit,
    onSetReverbEnabled: (Boolean) -> Unit,
    onApplyPreset: (EqualizerPresetType) -> Unit,
    onSetBandGain: (Int, Float) -> Unit,
    onSetBassBoost: (Int) -> Unit,
    onSetVirtualizer: (Int) -> Unit,
    onSetPreAmpGain: (Float) -> Unit,
    onSetReverbMode: (ReverbMode) -> Unit,
    onUpdateReverb: (
        wetDryMix: Int?,
        decayTime: Int?,
        roomSize: Int?,
        preDelay: Int?,
        damping: Int?,
        diffusion: Int?,
        stereoWidth: Int?
    ) -> Unit,
    onToggleBypassComparison: () -> Unit,
    onResetToDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAnimeTheme.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(theme.backgroundColor),
        contentPadding = PaddingValues(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 120.dp)
    ) {
        // Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("equalizer_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = theme.onSurfaceColor
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Equalizador & Efeitos",
                        color = theme.onSurfaceColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                IconButton(
                    onClick = onResetToDefaults,
                    modifier = Modifier.testTag("equalizer_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = "Restaurar padrões",
                        tint = theme.accentColor
                    )
                }
            }
        }

        // Live Reactive Waveform
        item {
            MangaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = theme.accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Espectro de Frequência em Tempo Real",
                                color = theme.onSurfaceColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (isBypassed) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFFFF9800)
                            ) {
                                Text(
                                    text = "BYPASS ATIVO (ÁUDIO ORIGINAL)",
                                    color = Color.Black,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    WaveformVisualizer(
                        spectrumData = spectrumData,
                        isPlaying = isPlaying,
                        height = 54.dp,
                        barCount = 28
                    )
                }
            }
        }

        // 1. Equalizer Section Toggle & Presets
        item {
            MangaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Equalizer,
                                contentDescription = null,
                                tint = theme.accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Equalizador de 5 Bandas",
                                color = theme.onSurfaceColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Switch(
                            checked = equalizerSettings.isEnabled,
                            onCheckedChange = onSetEqualizerEnabled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = theme.primaryColor,
                                uncheckedTrackColor = theme.cardColor
                            ),
                            modifier = Modifier.testTag("equalizer_toggle_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Preset Chips
                    Text(
                        text = "Presets de Equalização",
                        color = theme.onSurfaceColor.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(EqualizerPresetType.values()) { preset ->
                            val isSelected = equalizerSettings.currentPreset == preset
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) theme.primaryColor else theme.surfaceColor,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) theme.accentColor else theme.primaryColor.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onApplyPreset(preset) }
                            ) {
                                Text(
                                    text = preset.displayName,
                                    color = if (isSelected) Color.White else theme.onSurfaceColor,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 5 Frequency Band Sliders (60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        equalizerSettings.bands.forEach { band ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = String.format(Locale.getDefault(), "%+.1f dB", band.gainDb),
                                    color = theme.accentColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Slider(
                                    value = band.gainDb,
                                    onValueChange = { onSetBandGain(band.index, it) },
                                    valueRange = -12f..12f,
                                    enabled = equalizerSettings.isEnabled && !isBypassed,
                                    colors = SliderDefaults.colors(
                                        thumbColor = theme.accentColor,
                                        activeTrackColor = theme.primaryColor,
                                        inactiveTrackColor = theme.surfaceColor
                                    ),
                                    modifier = Modifier.fillMaxWidth(0.9f)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = band.label,
                                    color = theme.onSurfaceColor.copy(alpha = 0.7f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Extra Controls: Bass Boost, 3D Sound (Virtualizer), Pre-Amp
        item {
            MangaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Controles de Graves & Espacialidade",
                        color = theme.onSurfaceColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Bass Boost Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Bass Boost (Graves)", color = theme.onSurfaceColor, fontSize = 13.sp)
                        Text(
                            text = "${(equalizerSettings.bassBoostStrength / 10)}%",
                            color = theme.accentColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = equalizerSettings.bassBoostStrength.toFloat(),
                        onValueChange = { onSetBassBoost(it.toInt()) },
                        valueRange = 0f..1000f,
                        enabled = equalizerSettings.isEnabled && !isBypassed,
                        colors = SliderDefaults.colors(
                            thumbColor = theme.accentColor,
                            activeTrackColor = theme.primaryColor
                        ),
                        modifier = Modifier.testTag("bass_boost_slider")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3D Audio Virtualizer Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Som 3D (Virtualizer)", color = theme.onSurfaceColor, fontSize = 13.sp)
                        Text(
                            text = "${(equalizerSettings.virtualizerStrength / 10)}%",
                            color = theme.accentColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = equalizerSettings.virtualizerStrength.toFloat(),
                        onValueChange = { onSetVirtualizer(it.toInt()) },
                        valueRange = 0f..1000f,
                        enabled = equalizerSettings.isEnabled && !isBypassed,
                        colors = SliderDefaults.colors(
                            thumbColor = theme.accentColor,
                            activeTrackColor = theme.primaryColor
                        ),
                        modifier = Modifier.testTag("virtualizer_slider")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Pre-Amp Gain Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Ganho Pré-Amplificação", color = theme.onSurfaceColor, fontSize = 13.sp)
                        Text(
                            text = String.format(Locale.getDefault(), "%+.1f dB", equalizerSettings.preAmpGainDb),
                            color = theme.accentColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = equalizerSettings.preAmpGainDb,
                        onValueChange = onSetPreAmpGain,
                        valueRange = -6f..6f,
                        enabled = equalizerSettings.isEnabled && !isBypassed,
                        colors = SliderDefaults.colors(
                            thumbColor = theme.accentColor,
                            activeTrackColor = theme.primaryColor
                        )
                    )
                }
            }
        }

        // 3. REVERB EFFECTS SECTION (Mandatory Feature 7)
        item {
            MangaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SurroundSound,
                                contentDescription = null,
                                tint = theme.accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Reverb Effects",
                                    color = theme.onSurfaceColor,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "Processamento acústico em tempo real",
                                    color = theme.accentColor,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Switch(
                            checked = reverbSettings.isEnabled,
                            onCheckedChange = onSetReverbEnabled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = theme.primaryColor,
                                uncheckedTrackColor = theme.cardColor
                            ),
                            modifier = Modifier.testTag("reverb_toggle_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // A/B Comparison Button
                    Button(
                        onClick = onToggleBypassComparison,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ab_compare_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBypassed) Color(0xFFFF9800) else theme.primaryContainerColor
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CompareArrows,
                            contentDescription = null,
                            tint = if (isBypassed) Color.Black else theme.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBypassed) "Ouvindo Áudio Original (Bypass)" else "Comparar com Original (A/B)",
                            color = if (isBypassed) Color.Black else theme.onSurfaceColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Reverb Mode Selector Chips (Room, Studio, Hall, Cathedral, Plate, Arena, Vocal, Ambient, Custom)
                    Text(
                        text = "Modos de Reverberação",
                        color = theme.onSurfaceColor.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ReverbMode.values()) { mode ->
                            val isSelected = reverbSettings.mode == mode
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) theme.primaryColor else theme.surfaceColor,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) theme.accentColor else theme.primaryColor.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSetReverbMode(mode) }
                            ) {
                                Text(
                                    text = mode.displayName,
                                    color = if (isSelected) Color.White else theme.onSurfaceColor,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = reverbSettings.mode.description,
                        color = theme.accentColor,
                        fontSize = 12.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Reverb Sliders: Wet/Dry, Decay Time, Room Size, Pre-Delay, Damping, Diffusion, Stereo Width
                    ReverbParamSlider(
                        label = "Wet/Dry Mix",
                        valueText = "${reverbSettings.wetDryMixPercent}%",
                        value = reverbSettings.wetDryMixPercent.toFloat(),
                        valueRange = 0f..100f,
                        enabled = reverbSettings.isEnabled && !isBypassed,
                        onValueChange = { onUpdateReverb(it.toInt(), null, null, null, null, null, null) }
                    )

                    ReverbParamSlider(
                        label = "Decay Time (Tempo de Decaimento)",
                        valueText = "${reverbSettings.decayTimeMs} ms",
                        value = reverbSettings.decayTimeMs.toFloat(),
                        valueRange = 100f..10000f,
                        enabled = reverbSettings.isEnabled && !isBypassed,
                        onValueChange = { onUpdateReverb(null, it.toInt(), null, null, null, null, null) }
                    )

                    ReverbParamSlider(
                        label = "Room Size (Tamanho da Sala)",
                        valueText = "${reverbSettings.roomSizePercent}%",
                        value = reverbSettings.roomSizePercent.toFloat(),
                        valueRange = 0f..100f,
                        enabled = reverbSettings.isEnabled && !isBypassed,
                        onValueChange = { onUpdateReverb(null, null, it.toInt(), null, null, null, null) }
                    )

                    ReverbParamSlider(
                        label = "Pre-Delay",
                        valueText = "${reverbSettings.preDelayMs} ms",
                        value = reverbSettings.preDelayMs.toFloat(),
                        valueRange = 0f..200f,
                        enabled = reverbSettings.isEnabled && !isBypassed,
                        onValueChange = { onUpdateReverb(null, null, null, it.toInt(), null, null, null) }
                    )

                    ReverbParamSlider(
                        label = "Damping (Amortecimento)",
                        valueText = "${reverbSettings.dampingPercent}%",
                        value = reverbSettings.dampingPercent.toFloat(),
                        valueRange = 0f..100f,
                        enabled = reverbSettings.isEnabled && !isBypassed,
                        onValueChange = { onUpdateReverb(null, null, null, null, it.toInt(), null, null) }
                    )

                    ReverbParamSlider(
                        label = "Diffusion (Difusão)",
                        valueText = "${reverbSettings.diffusionPercent}%",
                        value = reverbSettings.diffusionPercent.toFloat(),
                        valueRange = 0f..100f,
                        enabled = reverbSettings.isEnabled && !isBypassed,
                        onValueChange = { onUpdateReverb(null, null, null, null, null, it.toInt(), null) }
                    )

                    ReverbParamSlider(
                        label = "Stereo Width (Largura Estéreo)",
                        valueText = "${reverbSettings.stereoWidthPercent}%",
                        value = reverbSettings.stereoWidthPercent.toFloat(),
                        valueRange = 0f..100f,
                        enabled = reverbSettings.isEnabled && !isBypassed,
                        onValueChange = { onUpdateReverb(null, null, null, null, null, null, it.toInt()) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReverbParamSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    onValueChange: (Float) -> Unit
) {
    val theme = LocalAnimeTheme.current
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = theme.onSurfaceColor, fontSize = 12.sp)
            Text(text = valueText, color = theme.accentColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = theme.accentColor,
                activeTrackColor = theme.primaryColor,
                inactiveTrackColor = theme.surfaceColor
            )
        )
    }
}
