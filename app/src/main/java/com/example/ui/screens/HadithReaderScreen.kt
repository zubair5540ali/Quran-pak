package com.example.ui.screens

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
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.HadithCatalog
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.HadithEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LuxuryIslamicCard

@Composable
fun HadithReaderScreen(
    collectionId: String,
    chapterNumber: Int,
    hadiths: List<HadithEntity>,
    prefs: UserPreferences,
    bookmarks: List<BookmarkEntity>,
    favorites: List<FavoriteEntity>,
    onLoadChapter: (String, Int, (Result<Int>) -> Unit) -> Unit,
    onToggleBookmark: (HadithEntity, Boolean) -> Unit,
    onToggleFavorite: (FavoriteEntity) -> Unit,
    onShareHadith: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val collection = remember(collectionId) { HadithCatalog.getCollection(collectionId) }
    val chapterTitle = remember(collection, chapterNumber) {
        collection.chapters.firstOrNull { it.number == chapterNumber }?.title ?: "Book $chapterNumber"
    }
    var isLoading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(collectionId, chapterNumber) {
        if (hadiths.size <= 2) {
            isLoading = true
            onLoadChapter(collectionId, chapterNumber) { res ->
                isLoading = false
                loadError = res.exceptionOrNull()?.message
            }
        }
    }

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = chapterTitle,
                subtitle = collection.title,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            isLoading = true
                            loadError = null
                            onLoadChapter(collectionId, chapterNumber) { res ->
                                isLoading = false
                                loadError = res.exceptionOrNull()?.message
                            }
                        }
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = "Sync chapter offline")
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
                    .testTag("hadith_reader_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isLoading) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Loading chapter narrations...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (loadError != null && hadiths.isEmpty()) {
                    item {
                        LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Could not load chapter online: $loadError", style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        isLoading = true
                                        loadError = null
                                        onLoadChapter(collectionId, chapterNumber) { res ->
                                            isLoading = false
                                            loadError = res.exceptionOrNull()?.message
                                        }
                                    }
                                ) { Text("Retry") }
                            }
                        }
                    }
                }

                if (hadiths.isEmpty() && !isLoading && loadError == null) {
                    item {
                        LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Tap below to load narrations for $chapterTitle.", style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        isLoading = true
                                        onLoadChapter(collectionId, chapterNumber) { res ->
                                            isLoading = false
                                            loadError = res.exceptionOrNull()?.message
                                        }
                                    }
                                ) { Text("Load Chapter") }
                            }
                        }
                    }
                }

                items(hadiths, key = { it.id }) { h ->
                    val isBookmarked = bookmarks.any { it.id == "hadith:${h.collectionId}:${h.hadithNumber}" }
                    val isFavorited = favorites.any { it.id == "hadith:${h.collectionId}:${h.hadithNumber}" }

                    LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = h.reference,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (h.narrator.isNotBlank()) {
                                        Text(
                                            text = "Narrated by ${h.narrator}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (h.grade.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = h.grade,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            if (h.arabicText.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = h.arabicText,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = ArabicFontFamily,
                                        fontSize = 22.sp,
                                        lineHeight = 36.sp
                                    ),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (prefs.showEnglishTranslation && h.englishText.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(h.englishText, style = MaterialTheme.typography.bodyLarge)
                            }

                            if (prefs.showUrduTranslation && h.urduText.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = h.urduText,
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

                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = { onToggleBookmark(h, isBookmarked) }) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Bookmark Hadith",
                                        tint = if (isBookmarked) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onToggleFavorite(
                                            FavoriteEntity(
                                                id = "hadith:${h.collectionId}:${h.hadithNumber}",
                                                category = "HADITH",
                                                title = h.reference,
                                                subtitle = h.englishText,
                                                arabicText = h.arabicText,
                                                refPrimary = h.chapterNumber,
                                                refSecondary = h.hadithNumber,
                                                refKey = h.collectionId
                                            )
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isFavorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favorite Hadith",
                                        tint = if (isFavorited) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        onShareHadith(
                                            h.reference,
                                            "${h.arabicText}\n\n${h.englishText}\n\n(${h.grade})"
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
        }
    }
}
