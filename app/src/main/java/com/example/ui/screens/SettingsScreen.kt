package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.catalog.RecitersCatalog
import com.example.data.local.AppLanguage
import com.example.data.local.AppThemeMode
import com.example.data.local.AsrJuristicMethod
import com.example.data.local.PrayerCalcMethod
import com.example.data.local.UserPreferences
import com.example.prayer.CityPreset
import com.example.prayer.LocationHelper
import com.example.ui.theme.LuxuryIslamicCard

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onTranslationsChange: (Boolean, Boolean) -> Unit,
    onReciterChange: (String) -> Unit,
    onPreferAyahSyncChange: (Boolean) -> Unit,
    onPrayerMethodChange: (PrayerCalcMethod) -> Unit,
    onAsrMethodChange: (AsrJuristicMethod) -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onAzanSoundChange: (Boolean) -> Unit,
    onAzanVibrateChange: (Boolean) -> Unit,
    onWifiOnlyChange: (Boolean) -> Unit,
    onHapticTasbeehChange: (Boolean) -> Unit,
    onOpenOfflineManager: () -> Unit
) {
    var showReciterDialog by remember { mutableStateOf(false) }
    var showPrayerMethodDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("settings_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Settings", style = MaterialTheme.typography.headlineMedium)
            }

            // Language & Theme
            item {
                LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Language & Appearance", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = prefs.language == lang,
                                    onClick = { onLanguageChange(lang) },
                                    label = { Text("${lang.nativeLabel} (${lang.label})") }
                                )
                            }
                        }
                        Text("Theme", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = prefs.themeMode == mode,
                                    onClick = { onThemeChange(mode) },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                    }
                }
            }

            // Quran Reader Display
            item {
                LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Quran Reader", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text("Arabic Font Size: ${prefs.arabicFontSizeSp.toInt()} sp", style = MaterialTheme.typography.bodyMedium)
                        Slider(
                            value = prefs.arabicFontSizeSp,
                            onValueChange = onFontSizeChange,
                            valueRange = 20f..40f
                        )
                        SettingsSwitchRow("Show English Translation", prefs.showEnglishTranslation) {
                            onTranslationsChange(it, prefs.showUrduTranslation)
                        }
                        SettingsSwitchRow("Show Urdu Translation", prefs.showUrduTranslation) {
                            onTranslationsChange(prefs.showEnglishTranslation, it)
                        }
                    }
                }
            }

            // Audio & Reciter
            item {
                LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Audio & Reciter", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showReciterDialog = true }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Default Reciter", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    RecitersCatalog.getReciter(prefs.selectedReciterId).name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text("Change", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        }
                        SettingsSwitchRow(
                            "Ayah-by-Ayah Sync Playback",
                            prefs.preferAyahSyncPlayback,
                            onPreferAyahSyncChange
                        )
                        SettingsSwitchRow(
                            "Download Only on Wi-Fi",
                            prefs.wifiOnlyDownloads,
                            onWifiOnlyChange
                        )
                        OutlinedButton(onClick = onOpenOfflineManager, modifier = Modifier.fillMaxWidth()) {
                            Text("Manage Offline Quran & Audio Downloads")
                        }
                    }
                }
            }

            // Prayer & Location
            item {
                LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Prayer Times & Azan", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showCityDialog = true }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Current Location", style = MaterialTheme.typography.bodyLarge)
                                Text(prefs.locationName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Text("Change", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPrayerMethodDialog = true }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Calculation Method", style = MaterialTheme.typography.bodyLarge)
                                Text(prefs.prayerMethod.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Text("Change", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text("Asr Juristic Method", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AsrJuristicMethod.entries.forEach { method ->
                                FilterChip(
                                    selected = prefs.asrMethod == method,
                                    onClick = { onAsrMethodChange(method) },
                                    label = { Text(if (method == AsrJuristicMethod.SHAFII) "Standard" else "Hanafi") }
                                )
                            }
                        }
                        SettingsSwitchRow("Azan Notification Sound", prefs.azanSoundEnabled, onAzanSoundChange)
                        SettingsSwitchRow("Notification Vibration", prefs.azanVibrateEnabled, onAzanVibrateChange)
                        SettingsSwitchRow("Tasbeeh Haptic Feedback", prefs.hapticTasbeehEnabled, onHapticTasbeehChange)
                    }
                }
            }

            // Privacy & About
            item {
                LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Privacy & About", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPrivacyDialog = true }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Privacy Policy & Data Handling", style = MaterialTheme.typography.bodyLarge)
                            Text("View", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text(
                            text = "QURAN & HADITH • Read • Listen • Learn",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • ${BuildConfig.APPLICATION_ID}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showReciterDialog) {
        AlertDialog(
            onDismissRequest = { showReciterDialog = false },
            title = { Text("Default Reciter") },
            text = {
                LazyColumn(modifier = Modifier.height(280.dp)) {
                    items(RecitersCatalog.reciters, key = { it.id }) { rec ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onReciterChange(rec.id)
                                    showReciterDialog = false
                                }
                                .padding(vertical = 10.dp)
                        ) {
                            Text(rec.name, style = MaterialTheme.typography.titleSmall)
                            Text("${rec.country} • ${rec.style}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { showReciterDialog = false }) { Text("Done") } }
        )
    }

    if (showPrayerMethodDialog) {
        AlertDialog(
            onDismissRequest = { showPrayerMethodDialog = false },
            title = { Text("Prayer Calculation Method") },
            text = {
                LazyColumn(modifier = Modifier.height(280.dp)) {
                    items(PrayerCalcMethod.entries) { method ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPrayerMethodChange(method)
                                    showPrayerMethodDialog = false
                                }
                                .padding(vertical = 10.dp)
                        ) {
                            Text(method.displayName, style = MaterialTheme.typography.titleSmall)
                            Text("Fajr ${method.fajrAngle}°", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { showPrayerMethodDialog = false }) { Text("Done") } }
        )
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("Select City") },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(LocationHelper.presetCities) { city ->
                        Text(
                            text = city.displayLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(city)
                                    showCityDialog = false
                                }
                                .padding(vertical = 10.dp)
                        )
                    }
                }
            },
            confirmButton = { Button(onClick = { showCityDialog = false }) { Text("Close") } }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy & Security") },
            text = {
                Text(
                    "Quran & Hadith operates without mandatory sign-in or personal account tracking. Your bookmarks, notes, reading progress, and Tasbeeh counts are stored locally on your device. Approximate location is used solely on-device for prayer times and Qibla direction, and network requests to Quran/Hadith archives use HTTPS.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = { Button(onClick = { showPrivacyDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
