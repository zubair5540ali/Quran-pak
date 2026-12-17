package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ReciterInfo
import com.example.data.catalog.RecitersCatalog
import com.example.data.catalog.SurahCatalog
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.FavoriteEntity
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.AyahNumberMedallion
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuxuryIslamicCard
import com.example.ui.theme.RoyalForestGreen

@Composable
fun ReciterDetailScreen(
    reciterId: String,
    favorites: List<FavoriteEntity>,
    downloadedAudio: List<DownloadedAudioEntity>,
    downloadingIds: Set<String>,
    onPlaySurah: (Int, ReciterInfo) -> Unit,
    onDownloadSurah: (Int, ReciterInfo) -> Unit,
    onDeleteDownloadedAudio: (String) -> Unit,
    onToggleFavorite: (ReciterInfo) -> Unit,
    onSetDefaultReciter: (String) -> Unit,
    onBack: () -> Unit
) {
    val reciter = remember(reciterId) { RecitersCatalog.getReciter(reciterId) }
    val isFav = favorites.any { it.id == "reciter:${reciter.id}" }

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = reciter.name,
                subtitle = reciter.country,
                onBack = onBack,
                actions = {
                    IconButton(onClick = { onToggleFavorite(reciter) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite reciter",
                            tint = if (isFav) AntiqueGold else MaterialTheme.colorScheme.onSurface
                        )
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
                    .testTag("reciter_detail_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .background(RoyalForestGreen, CircleShape)
                                    .border(2.dp, AntiqueGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = reciter.name.take(2).uppercase(),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = AntiqueGold
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = reciter.arabicName,
                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = ArabicFontFamily),
                                color = AntiqueGold
                            )
                            Text(
                                text = reciter.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryCream
                            )
                            Text(
                                text = "${reciter.country} • ${reciter.style}",
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryCream.copy(alpha = 0.85f)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = reciter.bio,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryCream.copy(alpha = 0.85f)
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { onSetDefaultReciter(reciter.id) }) {
                                Text("Set as Default Reciter")
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Available Surahs (114)",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(SurahCatalog.allSurahs, key = { it.number }) { surah ->
                    val dlId = "${reciter.id}:${surah.number}"
                    val isDownloaded = downloadedAudio.any { it.id == dlId }
                    val isDownloading = downloadingIds.contains(dlId)

                    LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AyahNumberMedallion(number = surah.number, size = 36.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(surah.englishName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${surah.arabicName} • ${surah.ayahCount} Ayahs",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isDownloading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            } else if (isDownloaded) {
                                IconButton(onClick = { onDeleteDownloadedAudio(dlId) }) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Downloaded offline, tap to delete",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            } else {
                                IconButton(onClick = { onDownloadSurah(surah.number, reciter) }) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Download Surah ${surah.englishName}"
                                    )
                                }
                            }
                            IconButton(onClick = { onPlaySurah(surah.number, reciter) }) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play Surah ${surah.englishName}",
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
