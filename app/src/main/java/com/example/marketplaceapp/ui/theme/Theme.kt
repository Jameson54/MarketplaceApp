package com.example.marketplaceapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Evergreen,
    onPrimary = Snow,
    primaryContainer = EvergreenLight,
    onPrimaryContainer = EvergreenDark,
    secondary = ChristmasRed,
    onSecondary = Snow,
    secondaryContainer = RedLight,
    onSecondaryContainer = RedDark,
    tertiary = GoldDark,
    onTertiary = Snow,
    tertiaryContainer = GoldLight,
    onTertiaryContainer = GoldInk,
    background = Snow,
    onBackground = Ink,
    surface = Snow,
    onSurface = Ink,
    surfaceVariant = Mist,
    onSurfaceVariant = Slate,
    error = ChristmasRed,
    onError = Snow,
    outline = Slate
)

private val DarkColorScheme = darkColorScheme(
    primary = Mint,
    onPrimary = EvergreenDark,
    primaryContainer = Evergreen,
    onPrimaryContainer = SnowMint,
    secondary = Coral,
    onSecondary = DeepRed,
    secondaryContainer = DeepRed,
    onSecondaryContainer = RedLight,
    tertiary = Gold,
    onTertiary = GoldInk,
    tertiaryContainer = GoldInk,
    onTertiaryContainer = GoldLight,
    background = NightForest,
    onBackground = SnowDim,
    surface = NightSurface,
    onSurface = SnowDim,
    surfaceVariant = NightVariant,
    onSurfaceVariant = Sage,
    error = Coral,
    onError = DeepRed,
    outline = OutlineGreen
)

@Composable
fun MarketplaceAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),

    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor -> if (darkTheme) DarkColorScheme else LightColorScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
