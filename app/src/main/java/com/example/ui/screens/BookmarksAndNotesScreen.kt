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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SearchHistoryEntity
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LuxuryIslamicCard

@Composable
fun BookmarksAndNotesScreen(
    bookmarks: List<BookmarkEntity>,
    favorites: List<FavoriteEntity>,
    notes: List<NoteEntity>,
    readingHistory: List<ReadingProgressEntity>,
    searchHistory: List<SearchHistoryEntity>,
    onOpenQuran: (Int, Int) -> Unit,
    onOpenHadith: (String, Int) -> Unit,
    onRemoveBookmark: (BookmarkEntity) -> Unit,
    onRemoveFavorite: (FavoriteEntity) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onClearSearchHistory: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = "Bookmarks & Notes",
                subtitle = "Saved Ayahs, Hadiths, Favorites & History",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .testTag("bookmarks_notes_screen")
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Bookmarks") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Favorites") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Notes") })
                    Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("History") })
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (selectedTab) {
                        0 -> {
                            if (bookmarks.isEmpty()) {
                                item { EmptyTabMessage("No bookmarks yet. Tap the bookmark icon while reading Quran or Hadith.") }
                            } else {
                                items(bookmarks, key = { it.id }) { bm ->
                                    LuxuryIslamicCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                if (bm.type == "QURAN") {
                                                    onOpenQuran(bm.primaryNumber, bm.secondaryNumber)
                                                } else {
                                                    onOpenHadith(bm.collectionId, bm.primaryNumber)
                                                }
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = AntiqueGold)
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(horizontal = 12.dp)
                                            ) {
                                                Text(bm.title, style = MaterialTheme.typography.titleSmall)
                                                if (bm.arabicPreview.isNotBlank()) {
                                                    Text(
                                                        bm.arabicPreview,
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ArabicFontFamily),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    bm.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(onClick = { onRemoveBookmark(bm) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Remove bookmark")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            if (favorites.isEmpty()) {
                                item { EmptyTabMessage("No favorites yet. Save Ayahs, Hadiths, Reciters, Duas, or Names of Allah.") }
                            } else {
                                items(favorites, key = { it.id }) { fav ->
                                    LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Favorite, contentDescription = null, tint = AntiqueGold)
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(horizontal = 12.dp)
                                            ) {
                                                Text(fav.title, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    fav.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(onClick = { onRemoveFavorite(fav) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Remove favorite")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            if (notes.isEmpty()) {
                                item { EmptyTabMessage("No personal reflection notes yet. Tap 'Add Note' under any Ayah in the Quran Reader.") }
                            } else {
                                items(notes, key = { it.id }) { note ->
                                    LuxuryIslamicCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onOpenQuran(note.surahNumber, note.ayahNumber) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(note.referenceLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                                Spacer(Modifier.height(4.dp))
                                                Text(note.noteText, style = MaterialTheme.typography.bodyMedium)
                                            }
                                            IconButton(onClick = { onDeleteNote(note.id) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete note")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            item {
                                Text("Reading History", style = MaterialTheme.typography.titleMedium)
                            }
                            if (readingHistory.isEmpty()) {
                                item { EmptyTabMessage("No reading history recorded yet.") }
                            } else {
                                items(readingHistory, key = { it.id }) { prog ->
                                    LuxuryIslamicCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onOpenQuran(prog.surahNumber, prog.ayahNumber) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(prog.surahName, style = MaterialTheme.typography.titleSmall)
                                            Text("Ayah ${prog.ayahNumber} / ${prog.totalAyahs}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }

                            if (searchHistory.isNotEmpty()) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Recent Searches", style = MaterialTheme.typography.titleMedium)
                                        TextButton(onClick = onClearSearchHistory) { Text("Clear") }
                                    }
                                }
                                items(searchHistory, key = { it.query }) { sh ->
                                    LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(sh.query, style = MaterialTheme.typography.bodyMedium)
                                            Text(sh.scope, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyTabMessage(message: String) {
    LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(18.dp)
        )
    }
}
