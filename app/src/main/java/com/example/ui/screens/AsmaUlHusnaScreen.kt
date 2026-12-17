package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.AllahName
import com.example.data.catalog.AsmaUlHusnaCatalog
import com.example.data.local.FavoriteEntity
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.AyahNumberMedallion
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuxuryIslamicCard
import java.util.Calendar

@Composable
fun AsmaUlHusnaScreen(
    favorites: List<FavoriteEntity>,
    onOpenDetail: (Int) -> Unit,
    onToggleFavorite: (AllahName) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val featured = remember(dayOfYear) { AsmaUlHusnaCatalog.featuredNameOfDay(dayOfYear) }

    val filtered = remember(query, favoritesOnly, favorites) {
        val q = query.trim().lowercase()
        AsmaUlHusnaCatalog.names.filter { item ->
            val isFav = favorites.any { it.id == "name:${item.number}" }
            val matchesFav = !favoritesOnly || isFav
            val matchesQuery = q.isEmpty() ||
                item.transliteration.lowercase().contains(q) ||
                item.englishMeaning.lowercase().contains(q) ||
                item.urduMeaning.contains(q) ||
                item.arabic.contains(q) ||
                item.number.toString() == q
            matchesFav && matchesQuery
        }
    }

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = "Asma-ul-Husna",
                subtitle = "99 Beautiful Names of Allah",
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
                    .testTag("asma_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = DeepEmerald,
                        border = BorderStroke(1.dp, AntiqueGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onOpenDetail(featured.number) }
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Daily Featured Name • #${featured.number}",
                                style = MaterialTheme.typography.labelLarge,
                                color = AntiqueGold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = featured.arabic,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = ArabicFontFamily,
                                    fontSize = 38.sp
                                ),
                                color = IvoryCream
                            )
                            Text(
                                text = "${featured.transliteration} — ${featured.englishMeaning}",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryCream
                            )
                            Text(
                                text = featured.urduMeaning,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = ArabicFontFamily),
                                color = AntiqueGold
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search 99 Names...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !favoritesOnly,
                            onClick = { favoritesOnly = false },
                            label = { Text("All 99") }
                        )
                        FilterChip(
                            selected = favoritesOnly,
                            onClick = { favoritesOnly = true },
                            label = { Text("Favorites") }
                        )
                    }
                }

                items(filtered, key = { it.number }) { item ->
                    val isFav = favorites.any { it.id == "name:${item.number}" }
                    LuxuryIslamicCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenDetail(item.number) }
                            .testTag("asma_item_${item.number}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AyahNumberMedallion(number = item.number, size = 38.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.transliteration, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text(item.englishMeaning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    item.urduMeaning,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = ArabicFontFamily),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                text = item.arabic,
                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = ArabicFontFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(onClick = { onToggleFavorite(item) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite ${item.transliteration}",
                                    tint = if (isFav) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
