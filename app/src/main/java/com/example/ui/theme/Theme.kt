package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = CitrineGold,
    onPrimary = Obsidian900,
    primaryContainer = CitrineGoldSoft,
    onPrimaryContainer = CitrineGold,
    secondary = CitrineAmber,
    onSecondary = Obsidian900,
    secondaryContainer = Obsidian700,
    onSecondaryContainer = TextWhite,
    tertiary = EmeraldProfit,
    onTertiary = Obsidian900,
    background = Obsidian900,
    onBackground = TextWhite,
    surface = Obsidian800,
    onSurface = TextWhite,
    surfaceVariant = Obsidian700,
    onSurfaceVariant = TextMutedDark,
    outline = BorderDark,
    outlineVariant = Obsidian600,
    error = CrimsonLoss,
    onError = TextWhite
)

private val LightColorScheme = lightColorScheme(
    primary = Obsidian800,
    onPrimary = CitrineGold,
    primaryContainer = CitrineGold,
    onPrimaryContainer = Obsidian800,
    secondary = CitrineGoldPressed,
    onSecondary = Obsidian900,
    secondaryContainer = SlateLightBg,
    onSecondaryContainer = TextDark,
    tertiary = EmeraldProfit,
    onTertiary = CardLight,
    background = SlateLightBg,
    onBackground = TextDark,
    surface = CardLight,
    onSurface = TextDark,
    surfaceVariant = CardLightElevated,
    onSurfaceVariant = TextMutedLight,
    outline = BorderLight,
    outlineVariant = BorderLight,
    error = CrimsonLoss,
    onError = CardLight
)

val HellTradeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun HellTradeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HellTradeTypography,
        shapes = HellTradeShapes,
        content = content
    )
}
