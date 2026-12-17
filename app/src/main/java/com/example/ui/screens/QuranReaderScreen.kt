package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.catalog.RecitersCatalog
import com.example.data.catalog.SurahCatalog
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.NoteEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.AyahNumberMedallion
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.GoldOrnamentalDivider
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.RoyalForestGreen

@Composable
fun QuranReaderScreen(
    surahNumber: Int,
    scrollToAyah: Int,
    ayahs: List<AyahEntity>,
    prefs: UserPreferences,
    bookmarks: List<BookmarkEntity>,
    favorites: List<FavoriteEntity>,
    notes: List<NoteEntity>,
    audioState: AudioPlaybackState,
    onLoadSurah: (Int) -> Unit,
    onSaveProgress: (Int, Int) -> Unit,
    onPlayFromAyah: (Int, Int) -> Unit,
    onToggleBookmark: (AyahEntity, Boolean) -> Unit,
    onToggleFavorite: (FavoriteEntity) -> Unit,
    onSaveNote: (Int, Int, String) -> Unit,
    onShareAyah: (String, String) -> Unit,
    onUpdateFontSize: (Float) -> Unit,
    onUpdateTranslations: (Boolean, Boolean) -> Unit,
    onNavigateToSurah: (Int) -> Unit,
    onBack: () -> Unit
) {
    val surahMeta = remember(surahNumber) { SurahCatalog.getSurah(surahNumber) }
    val listState = rememberLazyListState()
    var showReaderSettings by remember { mutableStateOf(false) }
    var noteTargetAyah by remember { mutableStateOf<AyahEntity?>(null) }

    LaunchedEffect(surahNumber) {
        onLoadSurah(surahNumber)
        onSaveProgress(surahNumber, scrollToAyah.coerceAtLeast(1))
    }

    LaunchedEffect(ayahs.size, scrollToAyah) {
        if (ayahs.isNotEmpty() && scrollToAyah > 1) {
            val idx = ayahs.indexOfFirst { it.numberInSurah == scrollToAyah }
            if (idx >= 0) {
                listState.scrollToItem(idx + 1)
            }
        }
    }

    // Genuine Ayah highlighting ONLY when Ayah-level sync is active for this Surah
    val activeSyncedAyah = if (audioState.hasAyahSync && audioState.surahNumber == surahNumber) {
        audioState.currentAyahInSurah
    } else null

    LaunchedEffect(activeSyncedAyah) {
        if (activeSyncedAyah != null && ayahs.isNotEmpty()) {
            val idx = ayahs.indexOfFirst { it.numberInSurah == activeSyncedAyah }
            if (idx >= 0) {
                listState.animateScrollToItem(idx + 1)
            }
        }
    }

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = surahMeta?.englishName ?: "Surah $surahNumber",
                subtitle = "${surahMeta?.arabicName ?: ""} • ${surahMeta?.ayahCount ?: 0} Ayahs",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { onPlayFromAyah(surahNumber, 1) },
                        modifier = Modifier.testTag("reader_play_surah")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play Surah recitation")
                    }
                    IconButton(
                        onClick = { showReaderSettings = true },
                        modifier = Modifier.testTag("reader_display_settings")
                    ) {
                        Icon(Icons.Default.TextFields, contentDescription = "Reader display settings")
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
                state = listState,
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .testTag("quran_reader_screen"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Surah Banner Header
                item(key = "surah_header") {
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
                                text = surahMeta?.arabicName ?: "",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = ArabicFontFamily,
                                    fontSize = 32.sp
                                ),
                                color = AntiqueGold
                            )
                            Text(
                                text = "${surahMeta?.englishName ?: ""} — ${surahMeta?.englishMeaning ?: ""}",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryCream
                            )
                            Text(
                                text = "${surahMeta?.revelationType ?: ""} • Juz ${surahMeta?.startJuz ?: 1} • Page ${surahMeta?.startPage ?: 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryCream.copy(alpha = 0.8f)
                            )
                            if (surahNumber != 1 && surahNumber != 9) {
                                Spacer(Modifier.height(12.dp))
                                GoldOrnamentalDivider(modifier = Modifier.size(width = 160.dp, height = 16.dp))
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = ArabicFontFamily,
                                        fontSize = 24.sp
                                    ),
                                    color = IvoryCream,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Reciter: ${RecitersCatalog.getReciter(prefs.selectedReciterId).name}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AntiqueGold
                            )
                        }
                    }
                }

                if (ayahs.isEmpty()) {
                    item(key = "loading_state") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Loading verified Surah text from AlQuran Cloud...",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { onLoadSurah(surahNumber) }) {
                                Text("Retry")
                            }
                        }
                    }
                } else {
                    items(ayahs, key = { it.globalNumber }) { ayah ->
                        val isSynced = activeSyncedAyah == ayah.numberInSurah
                        val isBookmarked = bookmarks.any { it.id == "quran:${ayah.surahNumber}:${ayah.numberInSurah}" }
                        val isFavorited = favorites.any { it.id == "ayah:${ayah.surahNumber}:${ayah.numberInSurah}" }
                        val ayahNotes = notes.filter { it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.numberInSurah }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSynced) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isSynced) 1.5.dp else 1.dp,
                                color = if (isSynced) AntiqueGold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ayah_card_${ayah.numberInSurah}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AyahNumberMedallion(number = ayah.numberInSurah, size = 34.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Juz ${ayah.juz} • Page ${ayah.page}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                onSaveProgress(ayah.surahNumber, ayah.numberInSurah)
                                                onPlayFromAyah(ayah.surahNumber, ayah.numberInSurah)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Play from Ayah ${ayah.numberInSurah}",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { onToggleBookmark(ayah, isBookmarked) }) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                contentDescription = "Bookmark Ayah ${ayah.numberInSurah}",
                                                tint = if (isBookmarked) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                onToggleFavorite(
                                                    FavoriteEntity(
                                                        id = "ayah:${ayah.surahNumber}:${ayah.numberInSurah}",
                                                        category = "AYAH",
                                                        title = "${surahMeta?.englishName ?: ""} ${ayah.surahNumber}:${ayah.numberInSurah}",
                                                        subtitle = ayah.englishText,
                                                        arabicText = ayah.arabicText,
                                                        refPrimary = ayah.surahNumber,
                                                        refSecondary = ayah.numberInSurah
                                                    )
                                                )
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isFavorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Favorite Ayah ${ayah.numberInSurah}",
                                                tint = if (isFavorited) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(10.dp))

                                Text(
                                    text = ayah.arabicText,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = ArabicFontFamily,
                                        fontSize = prefs.arabicFontSizeSp.sp,
                                        lineHeight = (prefs.arabicFontSizeSp * 1.65f).sp
                                    ),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (prefs.showEnglishTranslation && ayah.englishText.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = ayah.englishText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (prefs.showUrduTranslation && ayah.urduText.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = ayah.urduText,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = ArabicFontFamily,
                                            fontSize = 18.sp,
                                            lineHeight = 28.sp
                                        ),
                                        textAlign = TextAlign.End,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (ayahNotes.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    ayahNotes.forEach { note ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Note: ${note.noteText}",
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { noteTargetAyah = ayah }) {
                                        Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Add Note")
                                    }
                                    TextButton(
                                        onClick = {
                                            onShareAyah(
                                                "${surahMeta?.englishName ?: "Quran"} ${ayah.surahNumber}:${ayah.numberInSurah}",
                                                "${ayah.arabicText}\n\n${ayah.englishText}\n\n${ayah.urduText}"
                                            )
                                        }
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Share")
                                    }
                                }
                            }
                        }
                    }
                }

                // Prev / Next Surah Footer
                item(key = "surah_footer") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (surahNumber > 1) {
                            OutlinedButton(onClick = { onNavigateToSurah(surahNumber - 1) }) {
                                Text("← Previous Surah")
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }
                        if (surahNumber < 114) {
                            Button(onClick = { onNavigateToSurah(surahNumber + 1) }) {
                                Text("Next Surah →")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReaderSettings) {
        AlertDialog(
            onDismissRequest = { showReaderSettings = false },
            title = { Text("Reader Preferences") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Arabic Font Size: ${prefs.arabicFontSizeSp.toInt()} sp",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = prefs.arabicFontSizeSp,
                        onValueChange = onUpdateFontSize,
                        valueRange = 20f..40f
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("English Translation")
                        Switch(
                            checked = prefs.showEnglishTranslation,
                            onCheckedChange = { onUpdateTranslations(it, prefs.showUrduTranslation) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Urdu Translation")
                        Switch(
                            checked = prefs.showUrduTranslation,
                            onCheckedChange = { onUpdateTranslations(prefs.showEnglishTranslation, it) }
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showReaderSettings = false }) { Text("Done") }
            }
        )
    }

    if (noteTargetAyah != null) {
        val target = noteTargetAyah!!
        var noteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { noteTargetAyah = null },
            title = { Text("Note for ${surahMeta?.englishName ?: ""} ${target.surahNumber}:${target.numberInSurah}") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Personal reflection") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNote(target.surahNumber, target.numberInSurah, noteText)
                        noteTargetAyah = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { noteTargetAyah = null }) { Text("Cancel") }
            }
        )
    }
}
