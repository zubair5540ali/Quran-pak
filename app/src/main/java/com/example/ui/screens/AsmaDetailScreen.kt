package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.AllahName
import com.example.data.catalog.AsmaUlHusnaCatalog
import com.example.data.local.FavoriteEntity
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuxuryIslamicCard

@Composable
fun AsmaDetailScreen(
    nameNumber: Int,
    favorites: List<FavoriteEntity>,
    onToggleFavorite: (AllahName) -> Unit,
    onShare: (String, String) -> Unit,
    onNavigateToNumber: (Int) -> Unit,
    onBack: () -> Unit
) {
    val item = remember(nameNumber) {
        AsmaUlHusnaCatalog.names.getOrNull(nameNumber - 1) ?: AsmaUlHusnaCatalog.names.first()
    }
    val isFav = favorites.any { it.id == "name:${item.number}" }

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = item.transliteration,
                subtitle = "Name ${item.number} of 99",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { onToggleFavorite(item) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite name",
                            tint = if (isFav) AntiqueGold else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = {
                            onShare(
                                "${item.transliteration} (${item.arabic})",
                                "${item.englishMeaning}\n${item.urduMeaning}\n\n${item.explanation}"
                            )
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share name")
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
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .testTag("asma_detail_screen"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = DeepEmerald,
                    border = BorderStroke(1.5.dp, AntiqueGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = item.arabic,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = ArabicFontFamily,
                                fontSize = 52.sp
                            ),
                            color = AntiqueGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = item.transliteration,
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryCream
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = item.englishMeaning,
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryCream.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.urduMeaning,
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = ArabicFontFamily),
                            color = AntiqueGold
                        )
                    }
                }

                LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Meaning & Reflection",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = item.explanation,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { if (item.number > 1) onNavigateToNumber(item.number - 1) },
                        enabled = item.number > 1
                    ) {
                        Text("← Previous")
                    }
                    Button(
                        onClick = { if (item.number < 99) onNavigateToNumber(item.number + 1) },
                        enabled = item.number < 99
                    ) {
                        Text("Next →")
                    }
                }
            }
        }
    }
}
