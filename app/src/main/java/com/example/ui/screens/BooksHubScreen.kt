package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.HadithCollectionInfo
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuxuryIslamicCard

@Composable
fun BooksHubScreen(
    onOpenCollection: (String) -> Unit,
    onOpenDuas: () -> Unit,
    onOpenNames99: () -> Unit,
    onOpenSukoon: () -> Unit,
    onOpenTasbeeh: () -> Unit,
    onOpenIslamicAudio: () -> Unit,
    onOpenOfflineDownloads: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("books_hub_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.height(140.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hadith_bookshelf),
                            contentDescription = "Classical Islamic Hadith manuscripts",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(DeepEmerald.copy(alpha = 0.25f), DeepEmerald.copy(alpha = 0.88f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Authentic Hadith & Islamic Library",
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryCream
                            )
                            Text(
                                text = "7 Canonical Hadith Collections • Duas • 99 Names • Audio",
                                style = MaterialTheme.typography.bodySmall,
                                color = AntiqueGold
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        AssistChip(
                            onClick = onOpenDuas,
                            label = { Text("Duas & Azkar") },
                            leadingIcon = { Icon(Icons.Default.WbSunny, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onOpenNames99,
                            label = { Text("99 Names") },
                            leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onOpenSukoon,
                            label = { Text("Sukoon") },
                            leadingIcon = { Icon(Icons.Default.Spa, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onOpenTasbeeh,
                            label = { Text("Tasbeeh") },
                            leadingIcon = { Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onOpenIslamicAudio,
                            label = { Text("Islamic Audio") },
                            leadingIcon = { Icon(Icons.Default.LibraryMusic, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onOpenOfflineDownloads,
                            label = { Text("Offline Manager") },
                            leadingIcon = { Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Hadith Collections",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(HadithCatalog.collections, key = { it.id }) { collection ->
                HadithCollectionBookCard(
                    collection = collection,
                    onClick = { onOpenCollection(collection.id) }
                )
            }
        }
    }
}

@Composable
private fun HadithCollectionBookCard(
    collection: HadithCollectionInfo,
    onClick: () -> Unit
) {
    LuxuryIslamicCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("hadith_collection_${collection.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bespoke embossed book cover
            Box(
                modifier = Modifier
                    .size(width = 74.dp, height = 98.dp)
                    .background(Color(collection.coverColorHex), RoundedCornerShape(12.dp))
                    .border(1.5.dp, Color(collection.accentGoldHex), RoundedCornerShape(12.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(0.8.dp, Color(collection.accentGoldHex).copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = collection.arabicTitle,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = ArabicFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(collection.accentGoldHex),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = collection.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = collection.compiler,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = collection.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${collection.chapters.size} Curated Books • On-demand Chapters",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
