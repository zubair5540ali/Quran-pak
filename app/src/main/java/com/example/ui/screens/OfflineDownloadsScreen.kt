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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.SurahEntity
import com.example.data.repository.QuranDownloadProgress
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.LuxuryIslamicCard

@Composable
fun OfflineDownloadsScreen(
    surahs: List<SurahEntity>,
    cachedAyahCount: Int,
    quranProgress: QuranDownloadProgress,
    downloadedAudio: List<DownloadedAudioEntity>,
    onDownloadFullQuran: () -> Unit,
    onCancelQuranDownload: () -> Unit,
    onClearOptionalQuranCache: () -> Unit,
    onDeleteAudio: (String) -> Unit,
    onBack: () -> Unit
) {
    val downloadedSurahCount = surahs.count { it.isDownloaded }

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = "Offline Library",
                subtitle = "Quran & Audio Downloads",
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .testTag("offline_downloads_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Complete Quran Offline Dataset",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "$downloadedSurahCount / 114 Surahs cached ($cachedAyahCount / 6,236 Ayahs with Arabic, English & Urdu)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { (cachedAyahCount / 6236f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (quranProgress.isDownloading) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Syncing ${quranProgress.currentSurahName} (${quranProgress.completedSurahs}/114)...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (quranProgress.errorMessage != null) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = quranProgress.errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (quranProgress.isDownloading) {
                                    OutlinedButton(onClick = onCancelQuranDownload) {
                                        Text("Pause")
                                    }
                                } else {
                                    Button(
                                        onClick = onDownloadFullQuran,
                                        enabled = cachedAyahCount < 6236
                                    ) {
                                        Text(
                                            if (cachedAyahCount >= 6236) "All 114 Surahs Offline"
                                            else "Download Full Quran"
                                        )
                                    }
                                }
                                if (downloadedSurahCount > 5) {
                                    OutlinedButton(onClick = onClearOptionalQuranCache) {
                                        Text("Free Space")
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Downloaded Audio Recitations (${downloadedAudio.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                if (downloadedAudio.isEmpty()) {
                    item {
                        LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No offline MP3 recitations downloaded yet. Open any Reciter profile to download individual Surahs for offline listening.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(downloadedAudio, key = { it.id }) { audio ->
                        val sizeMb = audio.fileSizeBytes / (1024f * 1024f)
                        LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${audio.surahNumber}. ${audio.surahName}", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${audio.reciterName} • ${"%.1f".format(sizeMb)} MB",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteAudio(audio.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete offline audio")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
