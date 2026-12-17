package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.OfflineQuranSeeds
import com.example.data.catalog.ReciterInfo
import com.example.data.catalog.RecitersCatalog
import com.example.data.catalog.SukoonCatalog
import com.example.data.catalog.SurahCatalog
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.PlaybackHistoryEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.UserPreferences
import com.example.prayer.HijriCalendar
import com.example.prayer.PrayerTimeCalculator
import com.example.ui.AppStrings
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuxuryIslamicCard
import com.example.ui.theme.RoyalForestGreen
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    strings: AppStrings,
    prefs: UserPreferences,
    lastProgress: ReadingProgressEntity?,
    playbackHistory: List<PlaybackHistoryEntity>,
    bookmarks: List<BookmarkEntity>,
    favorites: List<FavoriteEntity>,
    onOpenQuranReader: (Int, Int) -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenSukoon: () -> Unit,
    onOpenDuas: () -> Unit,
    onOpenNames99: () -> Unit,
    onOpenTasbeeh: () -> Unit,
    onOpenReciter: (String) -> Unit,
    onPlaySurah: (Int, ReciterInfo) -> Unit,
    onOpenHadithReader: (String, Int) -> Unit,
    onOpenBookmarksNotes: () -> Unit,
    onOpenOfflineDownloads: () -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val calendar = remember(nowMillis / 60000L) { Calendar.getInstance() }
    val tomorrowCal = remember(nowMillis / 60000L) {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
    }
    val hijriDate = remember(calendar.get(Calendar.DAY_OF_YEAR)) {
        HijriCalendar.fromGregorian(calendar)
    }
    val gregorianLabel = remember(calendar.get(Calendar.DAY_OF_YEAR)) {
        SimpleDateFormat("EEEE, d MMM yyyy", Locale.getDefault()).format(calendar.time)
    }
    val todayTimes = remember(
        calendar.get(Calendar.DAY_OF_YEAR),
        prefs.latitude,
        prefs.longitude,
        prefs.prayerMethod,
        prefs.asrMethod
    ) {
        PrayerTimeCalculator.calculate(
            calendar, prefs.latitude, prefs.longitude, prefs.prayerMethod, prefs.asrMethod
        )
    }
    val tomorrowTimes = remember(
        tomorrowCal.get(Calendar.DAY_OF_YEAR),
        prefs.latitude,
        prefs.longitude,
        prefs.prayerMethod,
        prefs.asrMethod
    ) {
        PrayerTimeCalculator.calculate(
            tomorrowCal, prefs.latitude, prefs.longitude, prefs.prayerMethod, prefs.asrMethod
        )
    }

    val (nextPrayerName, nextPrayerDate) = PrayerTimeCalculator.nextPrayer(
        Date(nowMillis), todayTimes, tomorrowTimes
    )
    val diffSec = ((nextPrayerDate.time - nowMillis) / 1000L).coerceAtLeast(0L)
    val countdownText = "%02d:%02d:%02d".format(
        diffSec / 3600,
        (diffSec % 3600) / 60,
        diffSec % 60
    )
    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
    val dailyAyah = remember(dayOfYear) { OfflineQuranSeeds.dailyAyah(dayOfYear) }
    val dailyAyahSurah = remember(dailyAyah) { SurahCatalog.getSurah(dailyAyah.surahNumber) }
    val dailyHadith = remember(dayOfYear) { HadithCatalog.dailyHadith(dayOfYear) }
    val featuredReciter = remember(dayOfYear) { RecitersCatalog.featuredReciterForDay(dayOfYear) }
    val popularSurahs = remember { listOf(1, 36, 55, 67, 18, 112) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("home_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting & Hero Prayer Card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = DeepEmerald,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.background(
                            Brush.linearGradient(
                                listOf(RoyalForestGreen, DeepEmerald)
                            )
                        )
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.greeting,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = IvoryCream
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = gregorianLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IvoryCream.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = hijriDate.formattedEnglish(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AntiqueGold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = IvoryCream.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = onOpenQibla)
                                        .testTag("home_quick_qibla")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Explore,
                                            contentDescription = "Open Qibla Compass",
                                            tint = AntiqueGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = strings.qiblaCompass,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = IvoryCream
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = IvoryCream.copy(alpha = 0.10f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(onClick = onOpenPrayerTimes)
                                    .testTag("home_prayer_card")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Next: ${nextPrayerName.key} (${nextPrayerName.arabicName})",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = IvoryCream
                                            )
                                            Text(
                                                text = "${prefs.locationName} • ${timeFormatter.format(nextPrayerDate)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = IvoryCream.copy(alpha = 0.78f)
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = countdownText,
                                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                                color = AntiqueGold
                                            )
                                            Text(
                                                text = "Remaining",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = IvoryCream.copy(alpha = 0.72f)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        todayTimes.obligatoriesOnly().forEach { (pName, pDate) ->
                                            val isNext = pName == nextPrayerName
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = pName.key,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isNext) AntiqueGold else IvoryCream.copy(alpha = 0.75f)
                                                )
                                                Text(
                                                    text = SimpleDateFormat("H:mm", Locale.getDefault()).format(pDate),
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                                                    ),
                                                    color = IvoryCream
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Continue Reading Card
            item {
                val surahNum = lastProgress?.surahNumber ?: 1
                val ayahNum = lastProgress?.ayahNumber ?: 1
                val surahMeta = SurahCatalog.getSurah(surahNum)
                val progressFraction = if (lastProgress != null && lastProgress.totalAyahs > 0) {
                    (lastProgress.ayahNumber.toFloat() / lastProgress.totalAyahs.toFloat()).coerceIn(0f, 1f)
                } else 0.1f

                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenQuranReader(surahNum, ayahNum) }
                        .testTag("home_continue_reading")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = strings.continueReading,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = "${surahMeta?.englishName ?: "Al-Fatihah"} • Ayah $ayahNum",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                            Text(
                                text = surahMeta?.arabicName ?: "الفاتحة",
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = ArabicFontFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            // Quick Actions Grid Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Spiritual Companions",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickToolCard(
                            title = strings.duasAzkar,
                            icon = Icons.Default.WbSunny,
                            onClick = onOpenDuas,
                            modifier = Modifier.weight(1f).testTag("home_tool_azkar")
                        )
                        QuickToolCard(
                            title = strings.names99,
                            icon = Icons.Default.AutoAwesome,
                            onClick = onOpenNames99,
                            modifier = Modifier.weight(1f).testTag("home_tool_names")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickToolCard(
                            title = strings.digitalTasbeeh,
                            icon = Icons.Default.TouchApp,
                            onClick = onOpenTasbeeh,
                            modifier = Modifier.weight(1f).testTag("home_tool_tasbeeh")
                        )
                        QuickToolCard(
                            title = strings.offlineLibrary,
                            icon = Icons.Default.CloudDownload,
                            onClick = onOpenOfflineDownloads,
                            modifier = Modifier.weight(1f).testTag("home_tool_offline")
                        )
                    }
                }
            }

            // Sukoon Section Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenSukoon)
                        .testTag("home_sukoon_card")
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_sukoon_garden),
                                contentDescription = "Sukoon tranquil courtyard",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                DeepEmerald.copy(alpha = 0.15f),
                                                DeepEmerald.copy(alpha = 0.85f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Spa,
                                        contentDescription = null,
                                        tint = AntiqueGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "SUKOON",
                                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.5.sp),
                                        color = AntiqueGold
                                    )
                                }
                                Text(
                                    text = strings.sukoonSubtitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = IvoryCream
                                )
                            }
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(SukoonCatalog.states) { mood ->
                                AssistChip(
                                    onClick = onOpenSukoon,
                                    label = { Text(mood.title) }
                                )
                            }
                        }
                    }
                }
            }

            // Daily Ayah
            item {
                LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.dailyAyah,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${dailyAyahSurah?.englishName ?: ""} ${dailyAyah.surahNumber}:${dailyAyah.numberInSurah}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = dailyAyah.arabicText,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = ArabicFontFamily,
                                fontSize = 24.sp,
                                lineHeight = 40.sp
                            ),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = dailyAyah.englishText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (prefs.showUrduTranslation && dailyAyah.urduText.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = dailyAyah.urduText,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ArabicFontFamily),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { onOpenQuranReader(dailyAyah.surahNumber, dailyAyah.numberInSurah) }) {
                                Text("Open in Reader")
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Daily Hadith
            item {
                LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.dailyHadith,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = dailyHadith.grade,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = dailyHadith.arabicText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = ArabicFontFamily,
                                lineHeight = 32.sp
                            ),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = dailyHadith.englishText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dailyHadith.reference,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            TextButton(
                                onClick = {
                                    onOpenHadithReader(dailyHadith.collectionId, dailyHadith.chapterNumber)
                                }
                            ) {
                                Text("Read Hadith")
                            }
                        }
                    }
                }
            }

            // Featured Reciter
            item {
                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenReciter(featuredReciter.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(RoyalForestGreen, CircleShape)
                                .border(1.5.dp, AntiqueGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = AntiqueGold
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.featuredReciter,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = featuredReciter.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${featuredReciter.country} • ${featuredReciter.style}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onPlaySurah(1, featuredReciter) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play recitation", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Listen")
                        }
                    }
                }
            }

            // Popular Quran Recitations
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Popular Quran Recitations",
                        style = MaterialTheme.typography.titleLarge
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(popularSurahs) { surahNum ->
                            val surah = SurahCatalog.getSurah(surahNum)
                            if (surah != null) {
                                LuxuryIslamicCard(
                                    modifier = Modifier
                                        .width(172.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onOpenQuranReader(surah.number, 1) }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = surah.arabicName,
                                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = ArabicFontFamily),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = surah.englishName,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${surah.ayahCount} Ayahs",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            IconButton(onClick = { onPlaySurah(surah.number, featuredReciter) }) {
                                                Icon(
                                                    imageVector = Icons.Default.PlayArrow,
                                                    contentDescription = "Play ${surah.englishName}",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recently Played
            if (playbackHistory.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.recentlyPlayed,
                            style = MaterialTheme.typography.titleLarge
                        )
                        playbackHistory.take(3).forEach { entry ->
                            LuxuryIslamicCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (entry.surahNumber > 0) {
                                            onPlaySurah(entry.surahNumber, RecitersCatalog.getReciter(entry.reciterId))
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            entry.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Resume playback",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Favorites & Bookmarks Shortcut
            item {
                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenBookmarksNotes)
                        .testTag("home_bookmarks_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.favoritesBookmarks, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${bookmarks.size} Bookmarks • ${favorites.size} Favorites",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = AntiqueGold
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LuxuryIslamicCard(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
