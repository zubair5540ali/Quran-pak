package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.prayer.CityPreset
import com.example.prayer.HijriCalendar
import com.example.prayer.LocationHelper
import com.example.prayer.PrayerName
import com.example.prayer.PrayerNotificationHelper
import com.example.prayer.PrayerTimeCalculator
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuxuryIslamicCard
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun PrayerTimesScreen(
    prefs: UserPreferences,
    onRefreshGps: () -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onTogglePrayerAzan: (String, Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showCityDialog by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onRefreshGps()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val calendar = remember(nowMillis / 60000L) { Calendar.getInstance() }
    val tomorrow = remember(nowMillis / 60000L) { Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) } }
    val hijri = remember(calendar.get(Calendar.DAY_OF_YEAR)) { HijriCalendar.fromGregorian(calendar) }
    val todayTimes = remember(calendar.get(Calendar.DAY_OF_YEAR), prefs.latitude, prefs.longitude, prefs.prayerMethod, prefs.asrMethod) {
        PrayerTimeCalculator.calculate(calendar, prefs.latitude, prefs.longitude, prefs.prayerMethod, prefs.asrMethod)
    }
    val tomorrowTimes = remember(tomorrow.get(Calendar.DAY_OF_YEAR), prefs.latitude, prefs.longitude, prefs.prayerMethod, prefs.asrMethod) {
        PrayerTimeCalculator.calculate(tomorrow, prefs.latitude, prefs.longitude, prefs.prayerMethod, prefs.asrMethod)
    }
    val (nextName, nextDate) = PrayerTimeCalculator.nextPrayer(Date(nowMillis), todayTimes, tomorrowTimes)
    val diffSec = ((nextDate.time - nowMillis) / 1000L).coerceAtLeast(0L)
    val countdown = "%02d:%02d:%02d".format(diffSec / 3600, (diffSec % 3600) / 60, diffSec % 60)
    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    val notifMap = mapOf(
        PrayerName.FAJR to prefs.fajrAzanEnabled,
        PrayerName.DHUHR to prefs.dhuhrAzanEnabled,
        PrayerName.ASR to prefs.asrAzanEnabled,
        PrayerName.MAGHRIB to prefs.maghribAzanEnabled,
        PrayerName.ISHA to prefs.ishaAzanEnabled
    )

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = "Prayer Times & Azan",
                subtitle = hijri.formattedEnglish(),
                onBack = onBack,
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Prayer calculation settings")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .testTag("prayer_times_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = DeepEmerald,
                        border = BorderStroke(1.dp, AntiqueGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Next Prayer: ${nextName.key} (${nextName.arabicName})",
                                style = MaterialTheme.typography.titleMedium,
                                color = AntiqueGold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = countdown,
                                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                                color = IvoryCream
                            )
                            Text(
                                text = "Starts at ${timeFormatter.format(nextDate)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryCream.copy(alpha = 0.85f)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "${prefs.locationName} • ${prefs.prayerMethod.displayName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = IvoryCream.copy(alpha = 0.78f)
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (LocationHelper.hasLocationPermission(context)) {
                                    onRefreshGps()
                                } else {
                                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Use GPS")
                        }
                        OutlinedButton(
                            onClick = { showCityDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Pick City")
                        }
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !PrayerNotificationHelper.hasNotificationPermission(context)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Enable notification permission to receive Azan alerts.",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                ) {
                                    Text("Allow")
                                }
                            }
                        }
                    }
                }

                items(todayTimes.orderedEntries()) { (prayer, time) ->
                    val isNext = prayer == nextName
                    val notifEnabled = notifMap[prayer]
                    LuxuryIslamicCard(
                        containerColor = if (isNext) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        borderColor = if (isNext) AntiqueGold else MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prayer.key,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = prayer.arabicName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = ArabicFontFamily),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = timeFormatter.format(time),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            if (notifEnabled != null) {
                                Spacer(Modifier.width(8.dp))
                                IconButton(
                                    onClick = { onTogglePrayerAzan(prayer.key, !notifEnabled) }
                                ) {
                                    Icon(
                                        imageVector = if (notifEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                        contentDescription = "Toggle ${prayer.key} reminder",
                                        tint = if (notifEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("Select Location") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(LocationHelper.presetCities) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(city)
                                    showCityDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(city.displayLabel, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showCityDialog = false }) { Text("Close") }
            }
        )
    }
}
