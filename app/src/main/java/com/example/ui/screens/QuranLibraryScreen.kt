package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.SurahCatalog
import com.example.data.local.AyahEntity
import com.example.data.local.SurahEntity
import com.example.data.repository.QuranDownloadProgress
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.AyahNumberMedallion
import com.example.ui.theme.LuxuryIslamicCard
import kotlinx.coroutines.launch

@Composable
fun QuranLibraryScreen(
    surahs: List<SurahEntity>,
    cachedAyahCount: Int,
    downloadProgress: QuranDownloadProgress,
    onSearchAyahs: suspend (String) -> List<AyahEntity>,
    onRecordSearch: (String) -> Unit,
    onOpenSurah: (Int, Int, Int?) -> Unit,
    onOpenBookmarksNotes: () -> Unit,
    onOpenOfflineDownloads: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var ayahSearchResults by remember { mutableStateOf<List<AyahEntity>>(emptyList()) }
    var showJumpDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(searchQuery, selectedTab) {
        if (selectedTab == 2 && searchQuery.trim().length >= 2) {
            ayahSearchResults = onSearchAyahs(searchQuery.trim())
        } else if (searchQuery.isBlank()) {
            ayahSearchResults = emptyList()
        }
    }

    val filteredSurahs = remember(surahs, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) surahs
        else surahs.filter {
            it.englishName.lowercase().contains(q) ||
                it.englishMeaning.lowercase().contains(q) ||
                it.arabicName.contains(q) ||
                it.urduName.contains(q) ||
                it.number.toString() == q
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("quran_library_screen")
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "The Holy Quran",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "114 Surahs • 30 Juz • $cachedAyahCount / 6,236 Ayahs cached",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(
                        onClick = { showJumpDialog = true },
                        modifier = Modifier.testTag("quran_jump_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Jump to Surah, Juz, or Page"
                        )
                    }
                    IconButton(
                        onClick = onOpenBookmarksNotes,
                        modifier = Modifier.testTag("quran_bookmarks_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = "Bookmarks and Notes"
                        )
                    }
                }
            }

            // Offline banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenOfflineDownloads)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDownload,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (downloadProgress.isDownloading) {
                            "Downloading ${downloadProgress.currentSurahName} (${downloadProgress.completedSurahs}/114)..."
                        } else if (cachedAyahCount >= 6236) {
                            "Complete Quran (6,236 Ayahs) available offline"
                        } else {
                            "Tap to download all 114 Surahs for full offline reading"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Search box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        if (selectedTab == 2) "Search Ayah text (Arabic, English, Urdu)..."
                        else "Search Surah name or number (1–114)..."
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("quran_search_input")
            )

            Spacer(Modifier.height(8.dp))

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Surahs (114)") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Juz (30)") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Ayah Search") }
                )
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            LuxuryIslamicCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenSurah(surah.number, 1, null) }
                                    .testTag("surah_item_${surah.number}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AyahNumberMedallion(number = surah.number, size = 40.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = surah.englishName,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            if (surah.isDownloaded) {
                                                Spacer(Modifier.width(6.dp))
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Available offline",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${surah.englishMeaning} • ${surah.revelationType} • ${surah.ayahCount} Ayahs",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = surah.arabicName,
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = ArabicFontFamily),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(SurahCatalog.allJuz, key = { it.number }) { juz ->
                            val startSurah = SurahCatalog.getSurah(juz.startSurah)
                            val endSurah = SurahCatalog.getSurah(juz.endSurah)
                            LuxuryIslamicCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenSurah(juz.startSurah, juz.startAyah, juz.number) }
                                    .testTag("juz_item_${juz.number}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AyahNumberMedallion(number = juz.number, size = 40.dp, tint = AntiqueGold)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = juz.englishTitle,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "${startSurah?.englishName ?: ""} ${juz.startSurah}:${juz.startAyah} → ${endSurah?.englishName ?: ""} ${juz.endSurah}:${juz.endAyah}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = juz.arabicName,
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = ArabicFontFamily),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (searchQuery.trim().length < 2) {
                            item {
                                Text(
                                    text = "Enter at least 2 characters to search cached Arabic, English, and Urdu Ayahs. Download the full Quran in Offline Library for complete 6,236-Ayah search.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else if (ayahSearchResults.isEmpty()) {
                            item {
                                Text(
                                    text = "No cached Ayahs matched \"$searchQuery\".",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            items(ayahSearchResults, key = { it.globalNumber }) { ayah ->
                                val surahMeta = SurahCatalog.getSurah(ayah.surahNumber)
                                LuxuryIslamicCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            onRecordSearch(searchQuery)
                                            onOpenSurah(ayah.surahNumber, ayah.numberInSurah, null)
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "${surahMeta?.englishName ?: "Surah ${ayah.surahNumber}"} ${ayah.surahNumber}:${ayah.numberInSurah}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = ayah.arabicText,
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = ArabicFontFamily),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = ayah.englishText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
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

    if (showJumpDialog) {
        var surahInput by remember { mutableStateOf("1") }
        var ayahInput by remember { mutableStateOf("1") }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("Jump to Surah & Ayah") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = surahInput,
                        onValueChange = { surahInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Surah Number (1–114)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = ayahInput,
                        onValueChange = { ayahInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Ayah Number") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val s = surahInput.toIntOrNull()?.coerceIn(1, 114) ?: 1
                        val maxAyah = SurahCatalog.getSurah(s)?.ayahCount ?: 1
                        val a = ayahInput.toIntOrNull()?.coerceIn(1, maxAyah) ?: 1
                        showJumpDialog = false
                        onOpenSurah(s, a, null)
                    }
                ) {
                    Text("Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
