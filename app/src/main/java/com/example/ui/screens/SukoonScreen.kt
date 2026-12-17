package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.SukoonCatalog
import com.example.data.catalog.SukoonState
import com.example.data.local.FavoriteEntity
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.GoldOrnamentalDivider
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuxuryIslamicCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SukoonScreen(
    favorites: List<FavoriteEntity>,
    onPlayAyah: (Int, Int) -> Unit,
    onToggleFavorite: (FavoriteEntity) -> Unit,
    onShare: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var selectedState by remember { mutableStateOf(SukoonCatalog.states.first()) }
    val isFav = favorites.any { it.id == "sukoon:${selectedState.id}" }

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = "Sukoon",
                subtitle = "How is your heart today?",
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
                    .testTag("sukoon_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.height(132.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_sukoon_garden),
                                contentDescription = "Tranquil reflection garden",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(DeepEmerald.copy(alpha = 0.2f), DeepEmerald.copy(alpha = 0.85f))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "How is your heart today?",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = IvoryCream
                                )
                                Text(
                                    text = "Select what resonates with your heart for Quranic remembrance",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AntiqueGold
                                )
                            }
                        }
                    }
                }

                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SukoonCatalog.states.forEach { state ->
                            FilterChip(
                                selected = selectedState.id == state.id,
                                onClick = { selectedState = state },
                                label = { Text("${state.title} • ${state.urduTitle}") },
                                modifier = Modifier.testTag("sukoon_chip_${state.id}")
                            )
                        }
                    }
                }

                item {
                    SukoonGuidanceCard(
                        state = selectedState,
                        isFavorite = isFav,
                        onPlay = { onPlayAyah(selectedState.surahNumber, selectedState.ayahNumber) },
                        onToggleFavorite = {
                            onToggleFavorite(
                                FavoriteEntity(
                                    id = "sukoon:${selectedState.id}",
                                    category = "SUKOON",
                                    title = "Sukoon (${selectedState.title}) • ${selectedState.ayahReference}",
                                    subtitle = selectedState.englishAyah,
                                    arabicText = selectedState.arabicAyah,
                                    refPrimary = selectedState.surahNumber,
                                    refSecondary = selectedState.ayahNumber
                                )
                            )
                        },
                        onShare = {
                            onShare(
                                "Sukoon — ${selectedState.title} (${selectedState.ayahReference})",
                                "${selectedState.arabicAyah}\n\n${selectedState.englishAyah}\n\nDua: ${selectedState.duaArabic}\n${selectedState.duaEnglish}\n(${selectedState.duaReference})"
                            )
                        }
                    )
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = SukoonCatalog.disclaimer,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SukoonGuidanceCard(
    state: SukoonState,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.ayahReference,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Row {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Save Sukoon entry to favorites",
                            tint = if (isFavorite) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Default.Share, contentDescription = "Share Sukoon reflection")
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = state.arabicAyah,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = ArabicFontFamily,
                    fontSize = 26.sp,
                    lineHeight = 44.sp
                ),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            Text(text = state.englishAyah, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                text = state.urduAyah,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = ArabicFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 28.sp
                ),
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Listen to ${state.ayahReference}")
            }

            Spacer(Modifier.height(16.dp))
            GoldOrnamentalDivider(modifier = Modifier.fillMaxWidth().height(16.dp))
            Spacer(Modifier.height(14.dp))

            Text(
                text = "Authentic Prophetic Supplication",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = state.duaArabic,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = ArabicFontFamily,
                    lineHeight = 36.sp
                ),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = state.duaTransliteration,
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(text = state.duaEnglish, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = state.duaUrdu,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ArabicFontFamily),
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Reference: ${state.duaReference}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
