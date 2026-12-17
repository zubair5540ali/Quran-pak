package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ReciterInfo
import com.example.data.catalog.RecitersCatalog
import com.example.data.local.FavoriteEntity
import com.example.data.local.PlaybackHistoryEntity
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuxuryIslamicCard
import com.example.ui.theme.RoyalForestGreen
import java.util.Calendar

@Composable
fun RecitersScreen(
    favorites: List<FavoriteEntity>,
    playbackHistory: List<PlaybackHistoryEntity>,
    onOpenReciter: (String) -> Unit,
    onPlaySample: (ReciterInfo) -> Unit,
    onToggleFavoriteReciter: (ReciterInfo) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("All") }
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val featured = remember(dayOfYear) { RecitersCatalog.featuredReciterForDay(dayOfYear) }

    val filtered = remember(query, selectedCountry) {
        RecitersCatalog.reciters.filter { r ->
            val matchesCountry = selectedCountry == "All" || r.country == selectedCountry
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                r.name.lowercase().contains(q) ||
                r.arabicName.contains(q) ||
                r.country.lowercase().contains(q) ||
                r.style.lowercase().contains(q)
            matchesCountry && matchesQuery
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("reciters_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text("Quran Reciters", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "${RecitersCatalog.reciters.size} Verified Reciters • Authentic Murattal & Tartil Archives",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search reciter, country, or style...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reciters_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RecitersCatalog.countries) { country ->
                        FilterChip(
                            selected = selectedCountry == country,
                            onClick = { selectedCountry = country },
                            label = { Text(country) }
                        )
                    }
                }
            }

            // Featured Reciter of the Day
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DeepEmerald,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenReciter(featured.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .background(RoyalForestGreen, CircleShape)
                                .border(1.5.dp, AntiqueGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = featured.name.take(2).uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = AntiqueGold
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Featured Reciter of the Day",
                                style = MaterialTheme.typography.labelMedium,
                                color = AntiqueGold
                            )
                            Text(
                                text = featured.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryCream
                            )
                            Text(
                                text = "${featured.country} • ${featured.style}",
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryCream.copy(alpha = 0.8f)
                            )
                        }
                        IconButton(onClick = { onPlaySample(featured) }) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play featured reciter",
                                tint = AntiqueGold
                            )
                        }
                    }
                }
            }

            if (playbackHistory.isNotEmpty()) {
                item {
                    Text(
                        text = "Recently Played",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(playbackHistory.take(5), key = { it.id }) { item ->
                            LuxuryIslamicCard(
                                modifier = Modifier
                                    .width(180.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        val reciter = RecitersCatalog.reciters.firstOrNull { it.id == item.reciterId }
                                        if (reciter != null) onOpenReciter(reciter.id)
                                    }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text(
                                        item.reciterName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Popular & Verified Reciters",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(filtered, key = { it.id }) { reciter ->
                val isFav = favorites.any { it.id == "reciter:${reciter.id}" }
                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenReciter(reciter.id) }
                        .testTag("reciter_card_${reciter.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reciter.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = reciter.arabicName,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = ArabicFontFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${reciter.country} • ${reciter.style}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onToggleFavoriteReciter(reciter) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite ${reciter.name}",
                                tint = if (isFav) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onPlaySample(reciter) }) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play ${reciter.name}",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
