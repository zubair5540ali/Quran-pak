package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GoldOrnamentalDivider
import com.example.ui.theme.IslamicGeometricBackground
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.RoyalForestGreen
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onboardingCompleted: Boolean,
    onNavigateToHome: () -> Unit,
    onNavigateToOnboarding: () -> Unit
) {
    val scale = remember { Animatable(0.85f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(onboardingCompleted) {
        scale.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        alpha.animateTo(1f, animationSpec = tween(450))
        delay(850)
        if (onboardingCompleted) onNavigateToHome() else onNavigateToOnboarding()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RoyalForestGreen, DeepEmerald, ColorDeepSplashBottom)
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        IslamicGeometricBackground(
            modifier = Modifier.fillMaxSize(),
            lineColor = AntiqueGold.copy(alpha = 0.14f)
        )

        Column(
            modifier = Modifier
                .padding(32.dp)
                .scale(scale.value)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .border(2.dp, AntiqueGold, RoundedCornerShape(30.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_launcher_emblem),
                    contentDescription = "Quran and Hadith Emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = "القرآن والحديث",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = ArabicFontFamily,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = AntiqueGold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "QURAN & HADITH",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                ),
                color = IvoryCream,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))

            GoldOrnamentalDivider(modifier = Modifier.size(width = 180.dp, height = 20.dp))

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Read  •  Listen  •  Learn",
                style = MaterialTheme.typography.titleMedium.copy(
                    letterSpacing = 1.4.sp
                ),
                color = IvoryCream.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )
        }
    }
}

private val ColorDeepSplashBottom = androidx.compose.ui.graphics.Color(0xFF04382A)
