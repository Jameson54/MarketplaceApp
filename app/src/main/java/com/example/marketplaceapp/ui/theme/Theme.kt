package com.example.marketplaceapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HassleDarkColorScheme = darkColorScheme(
    primary = BrandGold,
    onPrimary = TextOnGold,
    primaryContainer = BrandGoldTint,
    onPrimaryContainer = BrandGoldBright,
    secondary = AccentViolet,
    onSecondary = Color.White,
    secondaryContainer = AccentVioletTint,
    onSecondaryContainer = AccentViolet,
    tertiary = OnlineGreen,
    onTertiary = Color(0xFF041C0C),
    tertiaryContainer = OnlineGreenTint,
    onTertiaryContainer = OnlineGreen,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CarbonSurface,
    onSurface = TextPrimary,
    surfaceVariant = CarbonElevated,
    onSurfaceVariant = TextSecondary,
    outline = CarbonBorder,
    outlineVariant = CarbonBorderSubtle,
    error = StreetCrimson,
    onError = Color.White,
    errorContainer = StreetCrimsonTint,
    onErrorContainer = Color(0xFFFF8A84)
)

@Composable
fun MarketplaceAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HassleDarkColorScheme,
        typography = Typography,
        content = content
    )
}
