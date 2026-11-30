package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AppShortcut
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AnimationIntensity
import com.example.data.update.UpdateInfo
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.IconCustomizationDialog
import com.example.ui.components.MangaCard
import com.example.ui.theme.LocalAnimeTheme
import com.example.util.DynamicIconManager

@Composable
fun SettingsScreen(
    animationIntensity: AnimationIntensity,
    sleepTimerSeconds: Int?,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    batterySaverEnabled: Boolean,
    activeIconId: String,
    isAutoSyncIconEnabled: Boolean,
    updateInfo: UpdateInfo?,
    isCheckingUpdate: Boolean,
    onBack: () -> Unit,
    onNavigateToThemes: () -> Unit,
    onNavigateToEqualizer: () -> Unit,
    onSetAnimationIntensity: (AnimationIntensity) -> Unit,
    onSetSleepTimer: (Int?) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleBatterySaver: (Boolean) -> Unit,
    onToggleAutoSyncIcon: (Boolean) -> Unit,
    onApplyIcon: (String) -> Unit,
    onResetDefaultIcon: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (String) -> Unit,
    onOpenReleasesPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAnimeTheme.current

    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showAnimationDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showIconManagementDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    val currentIconOption = DynamicIconManager.getIconOptionById(activeIconId)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(theme.backgroundColor),
        contentPadding = PaddingValues(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 120.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = theme.onSurfaceColor
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Configurações",
                        color = theme.onSurfaceColor,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Personalização, áudio e atualizações do MyatoMusic",
                        color = theme.accentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Section: Personalização do Ícone
        item {
            Text(
                text = "Personalização do Ícone",
                color = theme.onSurfaceColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        item {
            MangaCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Column {
                    // Active Icon Display
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showIconManagementDialog = true }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(currentIconOption.iconMipmapRes),
                            contentDescription = currentIconOption.name,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ícone Atual: ${currentIconOption.name}",
                                color = theme.onSurfaceColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Toque para alterar o ícone do aplicativo instalado",
                                color = theme.accentColor,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(theme.surfaceColor))

                    SettingsSwitchItem(
                        icon = Icons.Default.AppShortcut,
                        title = "Sincronizar Ícone com Tema Anime",
                        subtitle = "Troca automaticamente ao selecionar um novo anime",
                        checked = isAutoSyncIconEnabled,
                        onCheckedChange = onToggleAutoSyncIcon
                    )

                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(theme.surfaceColor))

                    SettingsNavigationItem(
                        icon = Icons.Default.RestartAlt,
                        title = "Restaurar Ícone Padrão",
                        subtitle = "Volta ao ícone clássico do MyatoMusic",
                        onClick = onResetDefaultIcon
                    )
                }
            }
        }

        // Section: Atualizações do MyatoMusic
        item {
            Text(
                text = "Atualizações do MyatoMusic",
                color = theme.onSurfaceColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
            )
        }

        item {
            MangaCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Column {
                    SettingsNavigationItem(
                        icon = Icons.Default.SystemUpdate,
                        title = "Verificar Atualizações no GitHub",
                        subtitle = if (updateInfo?.hasUpdate == true) "Nova versão disponível: v${updateInfo.latestVersionName}" else "Versão atual: v${updateInfo?.installedVersionName ?: "1.0"}",
                        onClick = {
                            showUpdateDialog = true
                            onCheckUpdates()
                        }
                    )
                }
            }
        }

        // Section: Áudio & Personalização
        item {
            Text(
                text = "Áudio & Reprodução",
                color = theme.onSurfaceColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
            )
        }

        item {
            MangaCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Column {
                    SettingsNavigationItem(
                        icon = Icons.Default.Palette,
                        title = "Temas Anime (20 Temas)",
                        subtitle = "Tema ativo: ${theme.name} (${theme.character})",
                        onClick = onNavigateToThemes
                    )
                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(theme.surfaceColor))
                    SettingsNavigationItem(
                        icon = Icons.Default.Equalizer,
                        title = "Equalizador & Reverb Effects",
                        subtitle = "5 bandas, graves, 3D e 9 modos de reverberação",
                        onClick = onNavigateToEqualizer
                    )
                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(theme.surfaceColor))
                    val timerText = if (sleepTimerSeconds != null && sleepTimerSeconds > 0) {
                        val mins = sleepTimerSeconds / 60
                        val secs = sleepTimerSeconds % 60
                        "Ativo: %02d:%02d restantes".format(mins, secs)
                    } else "Desativado"
                    SettingsNavigationItem(
                        icon = Icons.Default.Timer,
                        title = "Temporizador de Desligamento (Sleep Timer)",
                        subtitle = timerText,
                        onClick = { showSleepTimerDialog = true }
                    )
                }
            }
        }

        // Section: Interações e Animações
        item {
            Text(
                text = "Interação & Feedback",
                color = theme.onSurfaceColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
            )
        }

        item {
            MangaCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Column {
                    SettingsNavigationItem(
                        icon = Icons.Default.Animation,
                        title = "Intensidade das Animações",
                        subtitle = "${animationIntensity.displayName} • ${animationIntensity.description}",
                        onClick = { showAnimationDialog = true }
                    )
                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(theme.surfaceColor))
                    SettingsSwitchItem(
                        icon = Icons.Default.Vibration,
                        title = "Vibração ao Tocar nos Botões",
                        subtitle = "Feedback tátil a cada interação",
                        checked = hapticEnabled,
                        onCheckedChange = onToggleHaptic
                    )
                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(theme.surfaceColor))
                    SettingsSwitchItem(
                        icon = Icons.Default.VolumeUp,
                        title = "Sons da Interface",
                        subtitle = "Sons discretos ao clicar e navegar",
                        checked = soundEnabled,
                        onCheckedChange = onToggleSound
                    )
                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(theme.surfaceColor))
                    SettingsSwitchItem(
                        icon = Icons.Default.BatterySaver,
                        title = "Economia de Bateria",
                        subtitle = "Desativa espectro visual e efeitos pesados",
                        checked = batterySaverEnabled,
                        onCheckedChange = onToggleBatterySaver
                    )
                }
            }
        }

        // Section: Backup & Sobre
        item {
            Text(
                text = "Sistema & Armazenamento",
                color = theme.onSurfaceColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
            )
        }

        item {
            MangaCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsNavigationItem(
                        icon = Icons.Default.Restore,
                        title = "Backup e Restauração de Playlists",
                        subtitle = "Exportar ou restaurar suas playlists salvas",
                        onClick = { showBackupDialog = true }
                    )
                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(theme.surfaceColor))
                    SettingsNavigationItem(
                        icon = Icons.Default.Info,
                        title = "Sobre o MyatoMusic",
                        subtitle = "Versão 1.0 • The Boxer Anime Edition",
                        onClick = { showAboutDialog = true }
                    )
                }
            }
        }
    }

    // Icon Management Dialog
    if (showIconManagementDialog) {
        IconCustomizationDialog(
            currentIconId = activeIconId,
            isAutoSyncEnabled = isAutoSyncIconEnabled,
            onToggleAutoSync = onToggleAutoSyncIcon,
            onApplyIcon = { iconId ->
                onApplyIcon(iconId)
                showIconManagementDialog = false
            },
            onResetDefault = {
                onResetDefaultIcon()
                showIconManagementDialog = false
            },
            onDismiss = { showIconManagementDialog = false }
        )
    }

    // App Update Dialog
    if (showUpdateDialog) {
        AppUpdateDialog(
            updateInfo = updateInfo,
            isChecking = isCheckingUpdate,
            onCheckAgain = onCheckUpdates,
            onDownloadUpdate = onDownloadUpdate,
            onOpenReleasesPage = onOpenReleasesPage,
            onDismiss = { showUpdateDialog = false }
        )
    }

    // Sleep Timer Dialog
    if (showSleepTimerDialog) {
        AlertDialog(
            onDismissRequest = { showSleepTimerDialog = false },
            containerColor = theme.surfaceColor,
            title = {
                Text(
                    text = "Temporizador de Desligamento",
                    color = theme.onSurfaceColor,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    val timerOptions = listOf(
                        0 to "Desativado",
                        15 to "15 minutos",
                        30 to "30 minutos",
                        45 to "45 minutos",
                        60 to "1 hora",
                        90 to "1 hora e meia"
                    )

                    timerOptions.forEach { (mins, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetSleepTimer(if (mins == 0) null else mins)
                                    showSleepTimerDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (sleepTimerSeconds == null && mins == 0) ||
                                        (sleepTimerSeconds != null && sleepTimerSeconds / 60 in (mins - 2)..(mins + 2)),
                                onClick = {
                                    onSetSleepTimer(if (mins == 0) null else mins)
                                    showSleepTimerDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = theme.accentColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = label, color = theme.onSurfaceColor, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepTimerDialog = false }) {
                    Text("Fechar", color = theme.accentColor)
                }
            }
        )
    }

    // Animation Intensity Dialog
    if (showAnimationDialog) {
        AlertDialog(
            onDismissRequest = { showAnimationDialog = false },
            containerColor = theme.surfaceColor,
            title = {
                Text(
                    text = "Intensidade das Animações",
                    color = theme.onSurfaceColor,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    AnimationIntensity.values().forEach { intensity ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetAnimationIntensity(intensity)
                                    showAnimationDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = animationIntensity == intensity,
                                onClick = {
                                    onSetAnimationIntensity(intensity)
                                    showAnimationDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = theme.accentColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = intensity.displayName,
                                    color = theme.onSurfaceColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = intensity.description,
                                    color = theme.onSurfaceColor.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAnimationDialog = false }) {
                    Text("Concluir", color = theme.accentColor)
                }
            }
        )
    }

    // About Dialog
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = theme.surfaceColor,
            title = {
                Text(
                    text = "MyatoMusic — Anime Edition",
                    color = theme.onSurfaceColor,
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Column {
                    Text(
                        text = "Aplicativo profissional de reprodução musical offline inspirado na estética marcante de The Boxer (Yu).",
                        color = theme.onSurfaceColor.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "• 20 Temas de Anime com paleta e visual exclusivos\n" +
                                "• Sistema de ícones dinâmicos via Activity-Alias Android\n" +
                                "• Equalizador real de 5 bandas com presets\n" +
                                "• Sistema Reverb Effects com 9 modos acústicos\n" +
                                "• Comparação A/B de áudio em tempo real\n" +
                                "• Reprodução offline com suporte a MP3, WAV, FLAC, AAC, M4A, OGG\n" +
                                "• Persistência local segura com Room",
                        color = theme.accentColor,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK", color = theme.accentColor)
                }
            }
        )
    }

    // Backup Dialog
    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            containerColor = theme.surfaceColor,
            title = {
                Text(
                    text = "Backup de Playlists",
                    color = theme.onSurfaceColor,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Todas as suas playlists, músicas importadas e preferências de tema/ícone ficam salvas localmente no banco de dados do dispositivo de forma persistente.",
                    color = theme.onSurfaceColor.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { showBackupDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor)
                ) {
                    Text("Playlists Sincronizadas", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun SettingsNavigationItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val theme = LocalAnimeTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = theme.accentColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = theme.onSurfaceColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, color = theme.onSurfaceColor.copy(alpha = 0.55f), fontSize = 12.sp)
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val theme = LocalAnimeTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = theme.accentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(text = title, color = theme.onSurfaceColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, color = theme.onSurfaceColor.copy(alpha = 0.55f), fontSize = 12.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = theme.primaryColor,
                uncheckedTrackColor = theme.cardColor
            )
        )
    }
}
