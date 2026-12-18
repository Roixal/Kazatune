package com.kazatune.ui.settings

import com.kazatune.ui.component.EqualizerBottomSheet
import com.kazatune.ui.component.SleepTimerBottomSheet

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Wallpaper
import com.kazatune.viewmodel.UpdateViewModel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazatune.ui.theme.AccentColorPresets
import com.kazatune.ui.theme.AppAccentState
import com.kazatune.ui.theme.AppBackground
import com.kazatune.ui.theme.AppCardBackground
import com.kazatune.ui.theme.AppCardBorder
import com.kazatune.ui.theme.AppChipSurface
import com.kazatune.ui.theme.DinProFamily
import com.kazatune.ui.theme.RessoAccent
import com.kazatune.ui.theme.RessoDivider
import com.kazatune.ui.theme.RessoOnAccent
import com.kazatune.updater.model.UpdateStatus
import com.kazatune.viewmodel.SettingsViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel = koinViewModel(),
    updateViewModel: UpdateViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val quality by settingsViewModel.quality.collectAsStateWithLifecycle()
    val canvasEnabled by settingsViewModel.canvasEnabled.collectAsStateWithLifecycle()
    val normalizeVolume by settingsViewModel.normalizeVolume.collectAsStateWithLifecycle()
    val cacheSizeMb by settingsViewModel.cacheSizeMb.collectAsStateWithLifecycle()
    val songCacheLimitMb by settingsViewModel.songCacheLimitMb.collectAsStateWithLifecycle()
    val sleepTimerState by settingsViewModel.sleepTimerState.collectAsStateWithLifecycle()
    val isYtMusicLoggedIn by settingsViewModel.isYtMusicLoggedIn.collectAsStateWithLifecycle()
    val sponsorBlockEnabled by settingsViewModel.sponsorBlockEnabled.collectAsStateWithLifecycle()
    val crossfadeEnabled by settingsViewModel.crossfadeEnabled.collectAsStateWithLifecycle()
    val crossfadeDuration by settingsViewModel.crossfadeDuration.collectAsStateWithLifecycle()
    val crossfadeDjMode by settingsViewModel.crossfadeDjMode.collectAsStateWithLifecycle()
    val equalizerEnabled by settingsViewModel.equalizerEnabled.collectAsStateWithLifecycle()
    val equalizerPreset by settingsViewModel.equalizerPreset.collectAsStateWithLifecycle()
    val equalizerBands by settingsViewModel.equalizerBands.collectAsStateWithLifecycle()
    val equalizerBassBoost by settingsViewModel.equalizerBassBoost.collectAsStateWithLifecycle()
    val isAutoUpdateEnabled by updateViewModel.isAutoUpdateEnabled.collectAsStateWithLifecycle()
    val updateStatus by updateViewModel.updateStatus.collectAsStateWithLifecycle()

    val context = LocalContext.current

    var showAboutScreen by remember { mutableStateOf(false) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var showEqualizerSheet by remember { mutableStateOf(false) }

    if (showEqualizerSheet) {
        EqualizerBottomSheet(
            enabled = equalizerEnabled,
            activePreset = equalizerPreset,
            bandsDb = equalizerBands,
            bassBoostStrength = equalizerBassBoost,
            onToggleEnabled = { settingsViewModel.setEqualizerEnabled(it) },
            onSelectPreset = { settingsViewModel.selectEqualizerPreset(it) },
            onBandChange = { idx, gain -> settingsViewModel.setEqualizerBand(idx, gain) },
            onBassBoostChange = { settingsViewModel.setBassBoost(it) },
            onDismissRequest = { showEqualizerSheet = false }
        )
    }

    if (showSleepTimerSheet) {
        SleepTimerBottomSheet(
            timeRemainingMinutes = sleepTimerState.timeRemaining,
            onSetTimer = { mins -> settingsViewModel.setSleepTimer(mins) },
            onDismissRequest = { showSleepTimerSheet = false }
        )
    }

    if (showAboutScreen) {
        AboutScreen(
            onBack = { showAboutScreen = false },
            updateViewModel = updateViewModel
        )
        return
    }

    var showQualityDialog by remember { mutableStateOf(false) }
    var showCrossfadeDurationDialog by remember { mutableStateOf(false) }
    var showWebLoginDialog by remember { mutableStateOf(false) }
    var showCookieImportDialog by remember { mutableStateOf(false) }
    var cookieInputText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .padding(top = 12.dp)
    ) {
        // Screen Header
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section 1: Appearance
            item { SettingsSectionHeader("Appearance") }
            item {
                val activeAccent = RessoAccent
                var showAccentPicker by remember { mutableStateOf(false) }
                SettingsGroupCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAccentPicker = !showAccentPicker }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "UI Accent Color",
                                    fontFamily = DinProFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                val activeName = AccentColorPresets.firstOrNull { it.color == activeAccent }?.name ?: "Custom"
                                Text(
                                    text = activeName,
                                    fontFamily = DinProFamily,
                                    fontSize = 12.sp,
                                    color = activeAccent
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(activeAccent)
                                        .border(1.5.dp, Color.White, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = if (showAccentPicker) {
                                        Icons.Default.KeyboardArrowUp
                                    } else {
                                        Icons.Default.KeyboardArrowDown
                                    },
                                    contentDescription = "Toggle Color Picker",
                                    tint = Color(0x99FFFFFF)
                                )
                            }
                        }

                        AnimatedVisibility(visible = showAccentPicker) {
                            Column {
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AccentColorPresets.forEach { option ->
                                        val isSelected = option.color == activeAccent
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    AppAccentState.setAccentColor(context, option.color)
                                                }
                                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(option.color)
                                                    .border(
                                                        width = if (isSelected) 2.5.dp else 1.dp,
                                                        color = if (isSelected) Color.White else Color(0x33FFFFFF),
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Selected",
                                                        tint = if (option.color == Color(0xFFFFFFFF)) Color.Black else Color.White,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = option.name.substringAfter(" "),
                                                fontFamily = DinProFamily,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Color.White else Color(0x88FFFFFF)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    SettingsGroupDivider()
                    SettingsSwitchRow(
                        icon = Icons.Default.Wallpaper,
                        title = "AMOLED Pure Black Mode",
                        subtitle = "Use true #000000 black backgrounds across the app",
                        checked = AppAccentState.amoledModeEnabled,
                        onCheckedChange = { AppAccentState.setAmoledModeEnabled(context, it) }
                    )
                }
            }

            // Section 2: Account & Library Sync
            item { SettingsSectionHeader("Account & Library Sync") }
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AppChipSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isYtMusicLoggedIn) Icons.Default.CheckCircle else Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    tint = if (isYtMusicLoggedIn) Color(0xFF4CAF50) else RessoAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "YouTube Music Account",
                                    fontFamily = DinProFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isYtMusicLoggedIn) "Connected • Playlists & Library Synced" else "Sign in to access your YouTube Music library",
                                    fontFamily = DinProFamily,
                                    fontSize = 12.sp,
                                    color = if (isYtMusicLoggedIn) Color(0xFF81C784) else Color(0x99FFFFFF)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isYtMusicLoggedIn) {
                            Button(
                                onClick = { settingsViewModel.logoutYtMusic() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0x33FF0050),
                                    contentColor = RessoAccent
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = null,
                                    tint = RessoAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Sign Out",
                                    fontFamily = DinProFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { showWebLoginDialog = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RessoAccent,
                                        contentColor = RessoOnAccent
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Login,
                                        contentDescription = null,
                                        tint = RessoOnAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Web Sign In",
                                        fontFamily = DinProFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Button(
                                    onClick = { showCookieImportDialog = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AppChipSurface,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Key,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Paste Cookie",
                                        fontFamily = DinProFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Audio & Playback
            item { SettingsSectionHeader("Audio & Playback") }
            item {
                SettingsGroupCard {
                    SettingsItemRow(
                        icon = Icons.Default.HighQuality,
                        title = "Audio Quality",
                        subtitle = quality,
                        onClick = { showQualityDialog = true }
                    )
                    SettingsGroupDivider()
                    SettingsSwitchRow(
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        title = "Normalize Volume",
                        subtitle = "Maintains consistent volume across songs",
                        checked = normalizeVolume,
                        onCheckedChange = { settingsViewModel.toggleNormalizeVolume(it) }
                    )
                    SettingsGroupDivider()
                    SettingsSwitchRow(
                        icon = Icons.Default.Wallpaper,
                        title = "Canvas Motion Loops",
                        subtitle = "Stream short animated video loops when available",
                        checked = canvasEnabled,
                        onCheckedChange = { settingsViewModel.toggleCanvas(it) }
                    )
                    SettingsGroupDivider()
                    SettingsSwitchRow(
                        icon = Icons.Default.Bolt,
                        title = "SponsorBlock & Segment Skipping",
                        subtitle = "Skip sponsor segments, intros, and non-music interludes",
                        checked = sponsorBlockEnabled,
                        onCheckedChange = { settingsViewModel.toggleSponsorBlock(it) }
                    )
                    SettingsGroupDivider()
                    SettingsItemRow(
                        icon = Icons.Default.GraphicEq,
                        title = "10-Band Studio Equalizer",
                        subtitle = if (equalizerEnabled) "Active • Preset: $equalizerPreset" else "Bypassed (Flat)",
                        onClick = { showEqualizerSheet = true }
                    )
                }
            }

            // Section 4: DJ Mix & Crossfade
            item { SettingsSectionHeader("DJ Mix & Crossfade") }
            item {
                val mixLabel = when (crossfadeDuration) {
                    com.maxrave.domain.manager.DataStoreManager.CROSSFADE_DURATION_AUTO -> "Auto (BPM & Camelot Key Mix)"
                    else -> "${crossfadeDuration / 1000}s Crossfade"
                }
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Default.GraphicEq,
                        title = "Skim DJ Mix & Crossfade",
                        subtitle = "Seamless transitions between songs (customizable per playlist in Library)",
                        checked = crossfadeEnabled,
                        onCheckedChange = { settingsViewModel.toggleCrossfade(it) }
                    )
                    SettingsGroupDivider()
                    SettingsItemRow(
                        icon = Icons.Default.GraphicEq,
                        title = "Mix Transition Style",
                        subtitle = mixLabel,
                        onClick = { showCrossfadeDurationDialog = true }
                    )
                    SettingsGroupDivider()
                    SettingsSwitchRow(
                        icon = Icons.Default.GraphicEq,
                        title = "DJ EQ Filter Sweeps",
                        subtitle = "Apply low-pass & high-pass sweeps during crossfades",
                        checked = crossfadeDjMode,
                        onCheckedChange = { settingsViewModel.toggleCrossfadeDjMode(it) }
                    )
                    SettingsGroupDivider()
                    SettingsSwitchRow(
                        icon = Icons.Default.Wallpaper,
                        title = "DJ Transition Animation",
                        subtitle = "Show full-screen artwork transition while DJ mixing",
                        checked = AppAccentState.djMixAnimationEnabled,
                        onCheckedChange = { AppAccentState.setDjMixAnimationEnabled(context, it) }
                    )
                }
            }

            // Section 5: Storage & Timer
            item { SettingsSectionHeader("Storage & Timer") }
            item {
                val timerMinutes = if (sleepTimerState.timeRemaining > 0) sleepTimerState.timeRemaining else 0
                val timerText = if (timerMinutes > 0) "$timerMinutes min remaining" else "Timer Off"
                SettingsGroupCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AppChipSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storage,
                                    contentDescription = null,
                                    tint = RessoAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Stream & Canvas Cache",
                                    fontFamily = DinProFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$cacheSizeMb • Keeps downloads & library",
                                    fontFamily = DinProFamily,
                                    fontSize = 13.sp,
                                    color = Color(0x99FFFFFF)
                                )
                            }

                            Button(
                                onClick = { settingsViewModel.clearCache() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AppChipSurface,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CleaningServices,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Clear",
                                    fontFamily = DinProFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Max stream cache (applies on next start)",
                            fontFamily = DinProFamily,
                            fontSize = 12.sp,
                            color = Color(0x99FFFFFF)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val cacheLimitOptions = listOf(
                                256 to "256 MB",
                                512 to "512 MB",
                                1024 to "1 GB",
                                2048 to "2 GB"
                            )
                            cacheLimitOptions.forEach { (limitMb, label) ->
                                val isSelected = songCacheLimitMb == limitMb
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) RessoAccent else AppChipSurface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { settingsViewModel.setSongCacheLimitMb(limitMb) }
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = DinProFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) RessoOnAccent else Color(0xCCFFFFFF),
                                        modifier = Modifier.padding(vertical = 7.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    SettingsGroupDivider()

                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AppChipSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AvTimer,
                                    contentDescription = null,
                                    tint = RessoAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Auto Sleep Timer",
                                    fontFamily = DinProFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = timerText,
                                    fontFamily = DinProFamily,
                                    fontSize = 13.sp,
                                    color = if (timerMinutes > 0) RessoAccent else Color(0x99FFFFFF)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val presetMinutes = listOf(15, 30, 45, 60)
                            items(presetMinutes) { min ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = AppChipSurface,
                                    modifier = Modifier.clickable { settingsViewModel.setSleepTimer(min) }
                                ) {
                                    Text(
                                        text = "${min}m",
                                        fontFamily = DinProFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = AppChipSurface,
                                    modifier = Modifier.clickable { showSleepTimerSheet = true }
                                ) {
                                    Text(
                                        text = "Custom...",
                                        fontFamily = DinProFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0x28FF4D4F),
                                    modifier = Modifier.clickable { settingsViewModel.setSleepTimer(0) }
                                ) {
                                    Text(
                                        text = "Stop",
                                        fontFamily = DinProFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFFF6B6B),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 6: Updates & About
            item { SettingsSectionHeader("Updates & About") }
            item {
                val updateBadgeText = when (updateStatus) {
                    is UpdateStatus.UpdateAvailable -> "Update available"
                    is UpdateStatus.Downloading -> "Downloading..."
                    is UpdateStatus.ReadyToInstall -> "Ready to install"
                    else -> null
                }
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Default.Sync,
                        title = "Automatic Update Checking",
                        subtitle = "Periodically check for updates in the background",
                        checked = isAutoUpdateEnabled,
                        onCheckedChange = { updateViewModel.toggleAutoUpdate(it) }
                    )
                    SettingsGroupDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAboutScreen = true }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AppChipSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = RessoAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "About & Updates",
                                    fontFamily = DinProFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Version ${updateViewModel.currentVersionName} • Release Notes & Info",
                                    fontFamily = DinProFamily,
                                    fontSize = 12.sp,
                                    color = Color(0x88FFFFFF)
                                )
                            }
                        }
                        if (updateBadgeText != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RessoAccent.copy(alpha = 0.16f),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text(
                                    text = updateBadgeText,
                                    fontFamily = DinProFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RessoAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                            contentDescription = "Open About",
                            tint = Color(0x66FFFFFF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    // Interactive In-App WebView Login Dialog
    if (showWebLoginDialog) {
        Dialog(
            onDismissRequest = { showWebLoginDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sign in to YouTube Music",
                            fontFamily = DinProFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        IconButton(onClick = { showWebLoginDialog = false }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White
                            )
                        }
                    }

                    // Native WebView
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                                CookieManager.getInstance().setAcceptCookie(true)
                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        url?.let { currentUrl ->
                                            val cookies = CookieManager.getInstance().getCookie("https://music.youtube.com") ?: ""
                                            if (currentUrl.contains("music.youtube.com") && cookies.contains("SAPISID")) {
                                                settingsViewModel.loginWithCookie(cookies)
                                                showWebLoginDialog = false
                                            }
                                        }
                                    }
                                }
                                loadUrl("https://accounts.google.com/ServiceLogin?continue=https://music.youtube.com/")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        }
    }

    // Paste Cookie Import Dialog
    if (showCookieImportDialog) {
        AlertDialog(
            onDismissRequest = { showCookieImportDialog = false },
            containerColor = Color(0xFF1C1B24),
            title = {
                Text(
                    text = "Import YouTube Cookie",
                    fontFamily = DinProFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Column {
                    Text(
                        text = "Paste your full cookie header from music.youtube.com (containing SAPISID, SSID, etc.):",
                        fontFamily = DinProFamily,
                        fontSize = 13.sp,
                        color = Color(0x99FFFFFF)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = cookieInputText,
                        onValueChange = { cookieInputText = it },
                        placeholder = { Text("SAPISID=...; SSID=...; ...", color = Color(0x44FFFFFF)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RessoAccent,
                            unfocusedBorderColor = Color(0x33FFFFFF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (cookieInputText.isNotBlank()) {
                            settingsViewModel.loginWithCookie(cookieInputText)
                            showCookieImportDialog = false
                        }
                    }
                ) {
                    Text(
                        text = "Save",
                        fontFamily = DinProFamily,
                        color = RessoAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showCookieImportDialog = false }) {
                    Text(
                        text = "Cancel",
                        fontFamily = DinProFamily,
                        color = Color(0x88FFFFFF)
                    )
                }
            }
        )
    }

    // Mix Transition Style Dialog
    if (showCrossfadeDurationDialog) {
        val options = listOf(
            "Auto (BPM & Camelot Key Mix)" to com.maxrave.domain.manager.DataStoreManager.CROSSFADE_DURATION_AUTO,
            "3s Smooth Crossfade" to 3000,
            "5s Classic Crossfade" to 5000,
            "8s DJ Overlap" to 8000,
            "12s Extended Mix" to 12000
        )

        AlertDialog(
            onDismissRequest = { showCrossfadeDurationDialog = false },
            containerColor = Color(0xFF1C1B24),
            title = {
                Text(
                    text = "Mix Transition Style",
                    fontFamily = DinProFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Column {
                    options.forEach { (label, durationVal) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    settingsViewModel.setCrossfadeDuration(durationVal)
                                    settingsViewModel.toggleCrossfade(true)
                                    showCrossfadeDurationDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = crossfadeDuration == durationVal,
                                onClick = {
                                    settingsViewModel.setCrossfadeDuration(durationVal)
                                    settingsViewModel.toggleCrossfade(true)
                                    showCrossfadeDurationDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = RessoAccent,
                                    unselectedColor = Color(0x66FFFFFF)
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = label,
                                fontFamily = DinProFamily,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCrossfadeDurationDialog = false }) {
                    Text(
                        text = "Done",
                        fontFamily = DinProFamily,
                        color = RessoAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    // Audio Quality Dialog
    if (showQualityDialog) {
        val qualities = listOf(
            "Auto (Adaptive Best)" to "Auto",
            "High (160 kbps Opus)" to "High",
            "Medium (128 kbps)" to "Medium",
            "Low (64 kbps)" to "Low"
        )

        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            containerColor = Color(0xFF1C1B24),
            title = {
                Text(
                    text = "Streaming Audio Quality",
                    fontFamily = DinProFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Column {
                    qualities.forEach { (label, key) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    settingsViewModel.setQuality(key)
                                    showQualityDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = quality.startsWith(key, ignoreCase = true),
                                onClick = {
                                    settingsViewModel.setQuality(key)
                                    showQualityDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = RessoAccent,
                                    unselectedColor = Color(0x66FFFFFF)
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = label,
                                fontFamily = DinProFamily,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) {
                    Text(
                        text = "Done",
                        fontFamily = DinProFamily,
                        color = RessoAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontFamily = DinProFamily,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = RessoAccent,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )
}

@Composable
private fun SettingsGroupCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AppCardBackground,
        border = AppCardBorder,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun SettingsGroupDivider() {
    HorizontalDivider(
        color = RessoDivider,
        modifier = Modifier.padding(start = 68.dp, end = 16.dp)
    )
}

@Composable
private fun SettingsItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color = RessoAccent,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AppChipSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = DinProFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = DinProFamily,
                fontSize = 12.sp,
                color = Color(0x99FFFFFF)
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.NavigateNext,
            contentDescription = null,
            tint = Color(0x55FFFFFF),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AppChipSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RessoAccent,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = DinProFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = DinProFamily,
                fontSize = 12.sp,
                color = Color(0x99FFFFFF)
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = RessoOnAccent,
                checkedTrackColor = RessoAccent,
                uncheckedThumbColor = Color(0x88FFFFFF),
                uncheckedTrackColor = AppChipSurface
            )
        )
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    updateViewModel: UpdateViewModel = koinViewModel()
) {
    BackHandler(enabled = true) { onBack() }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .padding(top = 12.dp)
    ) {
        // Top Navigation Bar with Back Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "About Skim Music",
                fontFamily = DinProFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AppCardBackground,
border = AppCardBorder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF252430)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = RessoAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Skim Music",
                                    fontFamily = DinProFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Version ${updateViewModel.currentVersionName}",
                                    fontFamily = DinProFamily,
                                    fontSize = 12.sp,
                                    color = RessoAccent
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "A next-generation music streaming experience blending fluid vertical discovery feed with Apple's Liquid Glass aesthetics and the entire YouTube Music catalog without Ads.",
                            fontFamily = DinProFamily,
                            fontSize = 13.sp,
                            color = Color(0xCCFFFFFF),
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            // Updates Card inside About Screen
            item {
                AppUpdatesCard(
                    updateViewModel = updateViewModel,
                    onOpenDialog = { updateViewModel.openDialog() }
                )
            }

            // Core Features
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AppCardBackground,
border = AppCardBorder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Core Features",
                            fontFamily = DinProFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val features = listOf(
                            "Vertical Discovery Feed" to "Swipeable feed seeded from what you are listening to",
                            "Synced Lyrics" to "Scrolling lyrics with tap-to-seek and timing offset controls",
                            "Album Backdrop" to "Adaptive color gradients sampled from the current cover",
                            "Smart DJ Mixing" to "Auto BPM/key crossfades, filter sweeps, and artwork transitions",
                            "Landscape Mode" to "Split layout with large synced lyrics and album art",
                            "Themes & AMOLED" to "Nine accent presets including Monochrome and true black",
                            "Hook Jump & Canvas" to "Skip to the chorus and show looping Canvas motion clips",
                            "10-Band Equalizer" to "Presets, per-band sliders, and bass boost",
                            "Playlist Import" to "Match and import playlists from links or tracklists",
                            "SponsorBlock" to "Skip non-music segments automatically in the background"
                        )

                        features.forEach { (title, desc) ->
                            Column(modifier = Modifier.padding(vertical = 5.dp)) {
                                Text(
                                    text = title,
                                    fontFamily = DinProFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE2E2E8)
                                )
                                Text(
                                    text = desc,
                                    fontFamily = DinProFamily,
                                    fontSize = 11.sp,
                                    color = Color(0x88FFFFFF),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // Official Stable Release Page Button
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0x33FF0050),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://github.com/Roixal/Kazatune/releases/tag/Stable")
                            )
                            context.startActivity(intent)
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Official Stable Release",
                                fontFamily = DinProFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "github.com/Roixal/Kazatune/releases/tag/Stable",
                                fontFamily = DinProFamily,
                                fontSize = 11.sp,
                                color = Color(0xAAFFFFFF)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                            contentDescription = "Open Release Page",
                            tint = RessoAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Developers Section
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AppCardBackground,
border = AppCardBorder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Developers",
                            fontFamily = DinProFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Developer 1: KRISH KUMAR
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF201F2B),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/krixh15")
                                    )
                                    context.startActivity(intent)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF2D2C3D)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "KK",
                                            fontFamily = DinProFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        AsyncImage(
                                            model = "https://github.com/krixh15.png",
                                            contentDescription = "KRISH KUMAR",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "KRISH KUMAR",
                                            fontFamily = DinProFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "@kkrriish10",
                                            fontFamily = DinProFamily,
                                            fontSize = 12.sp,
                                            color = Color(0x88FFFFFF)
                                        )
                                    }
                                }
                                Text(
                                    text = "Founder/Developer",
                                    fontFamily = DinProFamily,
                                    fontSize = 12.sp,
                                    color = RessoAccent,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Developer 2: Roixal
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF201F2B),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/Roixal")
                                    )
                                    context.startActivity(intent)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF2D2C3D)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "RX",
                                            fontFamily = DinProFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        AsyncImage(
                                            model = "https://github.com/Roixal.png",
                                            contentDescription = "Roixal",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "Roixal",
                                            fontFamily = DinProFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "@Roixal",
                                            fontFamily = DinProFamily,
                                            fontSize = 12.sp,
                                            color = Color(0x88FFFFFF)
                                        )
                                    }
                                }
                                Text(
                                    text = "Co-Founder/Developer",
                                    fontFamily = DinProFamily,
                                    fontSize = 12.sp,
                                    color = RessoAccent,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
