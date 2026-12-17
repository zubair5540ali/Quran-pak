package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.DuasAzkarCatalog
import com.example.data.local.TasbeehHistoryEntity
import com.example.data.local.TasbeehStateEntity
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuxuryIslamicCard
import com.example.ui.theme.RoyalForestGreen

@Composable
fun TasbeehScreen(
    tasbeehState: TasbeehStateEntity?,
    tasbeehHistory: List<TasbeehHistoryEntity>,
    hapticEnabled: Boolean,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectPreset: (String, Int) -> Unit,
    onSelectTarget: (Int) -> Unit,
    onBack: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var showResetConfirm by remember { mutableStateOf(false) }

    val selectedId = tasbeehState?.selectedDhikrId ?: DuasAzkarCatalog.tasbeehPresets.first().id
    val preset = DuasAzkarCatalog.tasbeehPresets.firstOrNull { it.id == selectedId }
        ?: DuasAzkarCatalog.tasbeehPresets.first()
    val currentCount = tasbeehState?.currentCount ?: 0
    val targetCount = tasbeehState?.targetCount ?: preset.defaultTarget
    val todayTotal = tasbeehState?.todayTotal ?: 0
    val progress = (currentCount.toFloat() / targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val targets = listOf(33, 99, 100, 1000)

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = "Digital Tasbeeh",
                subtitle = "Today's Total: $todayTotal",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag("tasbeeh_reset_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset counter")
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
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .testTag("tasbeeh_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Dhikr presets
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DuasAzkarCatalog.tasbeehPresets, key = { it.id }) { p ->
                            FilterChip(
                                selected = p.id == preset.id,
                                onClick = { onSelectPreset(p.id, p.defaultTarget) },
                                label = { Text(p.title) }
                            )
                        }
                    }
                }

                // Target selector
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Target:", style = MaterialTheme.typography.labelLarge)
                        targets.forEach { t ->
                            FilterChip(
                                selected = targetCount == t,
                                onClick = { onSelectTarget(t) },
                                label = { Text("$t") }
                            )
                        }
                    }
                }

                // Active Dhikr card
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
                                text = preset.arabic,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = ArabicFontFamily,
                                    fontSize = 30.sp
                                ),
                                color = AntiqueGold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = preset.transliteration,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryCream
                            )
                            Text(
                                text = preset.englishMeaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryCream.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                // Large interactive Tasbeeh tap counter
                item {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 8.dp)
                            .size(230.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(2.dp, AntiqueGold.copy(alpha = 0.65f), CircleShape)
                            .clickable {
                                if (hapticEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                onIncrement()
                            }
                            .testTag("tasbeeh_tap_circle"),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(206.dp),
                            strokeWidth = 10.dp,
                            color = RoyalForestGreen,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = currentCount.toString(),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "of $targetCount",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tap to Count",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                if (tasbeehHistory.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved History",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    items(tasbeehHistory.take(8), key = { it.id }) { h ->
                        LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(h.dhikrTitle, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        h.arabicText,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = ArabicFontFamily),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "${h.countCompleted} / ${h.targetCount}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Counter?") },
            text = { Text("Your current count ($currentCount) will be saved to history if greater than zero, and the counter will reset to 0.") },
            confirmButton = {
                Button(
                    onClick = {
                        onReset()
                        showResetConfirm = false
                    }
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
