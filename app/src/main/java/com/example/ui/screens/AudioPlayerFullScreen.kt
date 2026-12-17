package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioRepeatMode
import com.example.data.catalog.ReciterInfo
import com.example.data.catalog.RecitersCatalog
import com.example.data.catalog.SurahCatalog
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.RoyalForestGreen

@Composable
fun AudioPlayerFullScreen(
    audioState: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onPrevAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onPrevSurah: () -> Unit,
    onNextSurah: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSwitchReciter: (ReciterInfo) -> Unit,
    onDownloadSurah: (Int, ReciterInfo) -> Unit,
    onOpenReader: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var showReciterPicker by remember { mutableStateOf(false) }
    val surah = remember(audioState.surahNumber) {
        if (audioState.surahNumber > 0) SurahCatalog.getSurah(audioState.surahNumber) else null
    }
    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = "Audio Player",
                subtitle = if (audioState.hasAyahSync) "Ayah-by-Ayah Sync Active" else "Full Audio Stream",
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
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
                    .testTag("audio_player_full_screen"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = DeepEmerald,
                    border = BorderStroke(1.5.dp, AntiqueGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .background(RoyalForestGreen, CircleShape)
                                .border(2.dp, AntiqueGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = "Quran Recitation",
                                tint = AntiqueGold,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        if (surah != null) {
                            Text(
                                text = surah.arabicName,
                                style = MaterialTheme.typography.headlineLarge.copy(fontFamily = ArabicFontFamily),
                                color = AntiqueGold
                            )
                        }
                        Text(
                            text = audioState.title.ifBlank { "No Audio Selected" },
                            style = MaterialTheme.typography.headlineSmall,
                            color = IvoryCream,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = audioState.reciterName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryCream.copy(alpha = 0.85f)
                        )
                        if (audioState.hasAyahSync && audioState.currentAyahInSurah != null) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AntiqueGold.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "Currently Reciting Ayah ${audioState.currentAyahInSurah}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AntiqueGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Seek bar
                Column(modifier = Modifier.fillMaxWidth()) {
                    val duration = audioState.durationMs.coerceAtLeast(1L)
                    Slider(
                        value = audioState.currentPositionMs.toFloat().coerceIn(0f, duration.toFloat()),
                        onValueChange = { onSeekTo(it.toLong()) },
                        valueRange = 0f..duration.toFloat()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(formatDurationMs(audioState.currentPositionMs), style = MaterialTheme.typography.labelMedium)
                        Text(formatDurationMs(audioState.durationMs), style = MaterialTheme.typography.labelMedium)
                    }
                }

                // Transport controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCycleRepeat) {
                        Icon(
                            imageVector = if (audioState.repeatMode == AudioRepeatMode.REPEAT_AYAH) {
                                Icons.Default.RepeatOne
                            } else {
                                Icons.Default.Repeat
                            },
                            contentDescription = "Repeat mode: ${audioState.repeatMode.label}",
                            tint = if (audioState.repeatMode == AudioRepeatMode.NONE) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }

                    IconButton(
                        onClick = if (audioState.hasAyahSync) onPrevAyah else onPrevSurah
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous",
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onTogglePlayPause)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (audioState.isPlaying) "Pause" else "Play",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = if (audioState.hasAyahSync) onNextAyah else onNextSurah
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next",
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    if (audioState.surahNumber > 0) {
                        IconButton(
                            onClick = {
                                onDownloadSurah(
                                    audioState.surahNumber,
                                    RecitersCatalog.getReciter(audioState.reciterId)
                                )
                            }
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Download Surah MP3")
                        }
                    } else {
                        Spacer(Modifier.size(48.dp))
                    }
                }

                // Speed chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Speed:", style = MaterialTheme.typography.labelLarge)
                    speeds.forEach { spd ->
                        FilterChip(
                            selected = audioState.playbackSpeed == spd,
                            onClick = { onSetSpeed(spd) },
                            label = { Text("${spd}x") }
                        )
                    }
                }

                if (audioState.surahNumber > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPrevSurah,
                            enabled = audioState.surahNumber > 1,
                            modifier = Modifier.weight(1f)
                        ) { Text("← Prev Surah") }
                        OutlinedButton(
                            onClick = onNextSurah,
                            enabled = audioState.surahNumber < 114,
                            modifier = Modifier.weight(1f)
                        ) { Text("Next Surah →") }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showReciterPicker = true },
                            modifier = Modifier.weight(1f)
                        ) { Text("Change Reciter") }
                        Button(
                            onClick = {
                                onOpenReader(
                                    audioState.surahNumber,
                                    audioState.currentAyahInSurah ?: 1
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Follow in Reader") }
                    }
                }
            }
        }
    }

    if (showReciterPicker) {
        AlertDialog(
            onDismissRequest = { showReciterPicker = false },
            title = { Text("Select Reciter") },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(RecitersCatalog.reciters, key = { it.id }) { rec ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSwitchReciter(rec)
                                    showReciterPicker = false
                                }
                                .padding(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            Text(rec.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("${rec.country} • ${rec.style}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showReciterPicker = false }) { Text("Close") }
            }
        )
    }
}
