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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.DuaItem
import com.example.data.catalog.DuasAzkarCatalog
import com.example.data.local.DuaCompletionEntity
import com.example.data.local.FavoriteEntity
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LuxuryIslamicCard

@Composable
fun DuasAzkarScreen(
    favorites: List<FavoriteEntity>,
    completionsToday: List<DuaCompletionEntity>,
    onRecordStep: (String, Int) -> Unit,
    onToggleFavorite: (DuaItem) -> Unit,
    onShare: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(DuasAzkarCatalog.categories.first()) }
    val itemsInCategory = remember(selectedCategory) {
        DuasAzkarCatalog.duas.filter { it.category == selectedCategory }
    }

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = "Duas & Daily Azkar",
                subtitle = "Verified Prophetic Supplications",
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
                    .testTag("duas_azkar_screen")
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(DuasAzkarCatalog.categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(itemsInCategory, key = { it.id }) { dua ->
                        val isFav = favorites.any { it.id == "dua:${dua.id}" }
                        val countDone = completionsToday.firstOrNull { it.duaId == dua.id }?.currentCount ?: 0
                        val completed = countDone >= dua.repeatTarget

                        LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dua.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        IconButton(onClick = { onToggleFavorite(dua) }) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Favorite dua",
                                                tint = if (isFav) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                onShare(
                                                    dua.title,
                                                    "${dua.arabic}\n\n${dua.transliteration}\n\n${dua.english}\n\n${dua.urdu}\n(${dua.reference})"
                                                )
                                            }
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = "Share dua")
                                        }
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = dua.arabic,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = ArabicFontFamily,
                                        fontSize = 24.sp,
                                        lineHeight = 40.sp
                                    ),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = dua.transliteration,
                                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(text = dua.english, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = dua.urdu,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ArabicFontFamily),
                                    textAlign = TextAlign.End,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Reference: ${dua.reference}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(Modifier.height(10.dp))

                                LinearProgressIndicator(
                                    progress = { (countDone.toFloat() / dua.repeatTarget.toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Progress today: $countDone / ${dua.repeatTarget}",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Button(
                                        onClick = {
                                            val next = if (completed) 0 else (countDone + 1)
                                            onRecordStep(dua.id, next)
                                        }
                                    ) {
                                        if (completed) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Completed")
                                        } else {
                                            Text("Recite (+1)")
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
