package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RoyalForestGreen,
    onPrimary = PureWhite,
    primaryContainer = SoftBeige,
    onPrimaryContainer = DeepEmerald,
    secondary = AntiqueGold,
    onSecondary = MainText,
    secondaryContainer = AntiqueGoldLight,
    onSecondaryContainer = MainText,
    tertiary = DeepEmerald,
    onTertiary = PureWhite,
    background = IvoryCream,
    onBackground = MainText,
    surface = PureWhite,
    onSurface = MainText,
    surfaceVariant = SoftBeige,
    onSurfaceVariant = SecondaryText,
    outline = AntiqueGold,
    outlineVariant = SubtleBorder,
    error = ErrorCrimson,
    onError = PureWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkForestBackground,
    primaryContainer = DarkForestSurfaceHigh,
    onPrimaryContainer = DarkIvoryText,
    secondary = AntiqueGold,
    onSecondary = DarkForestBackground,
    secondaryContainer = DarkForestSurfaceHigh,
    onSecondaryContainer = AntiqueGoldLight,
    tertiary = AntiqueGoldLight,
    onTertiary = DarkForestBackground,
    background = DarkForestBackground,
    onBackground = DarkIvoryText,
    surface = DarkForestSurface,
    onSurface = DarkIvoryText,
    surfaceVariant = DarkForestSurfaceHigh,
    onSurfaceVariant = DarkMutedText,
    outline = DarkGoldBorder,
    outlineVariant = DarkForestSurfaceHigh,
    error = DarkErrorCrimson,
    onError = DarkForestBackground
)

val QuranHadithShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun QuranAndHadithTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuranHadithTypography,
        shapes = QuranHadithShapes,
        content = content
    )
}
