package com.example.marketplaceapp.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.marketplaceapp.data.model.PropertyCategories

// Hassle-inspired Obsidian & Brand Gold gaming palette
val ObsidianBg = Color(0xFF0A0A0D)
val ObsidianVioletBg = Color(0xFF0E0A14)
val CarbonSurface = Color(0xFF151519)
val CarbonElevated = Color(0xFF1E1E24)
val CarbonBorder = Color(0xFF2D2D36)
val CarbonBorderSubtle = Color(0xFF22222A)

val BrandGold = Color(0xFFFFB110)
val BrandGoldBright = Color(0xFFFFD786)
val BrandGoldDeep = Color(0xFFE08B00)
val BrandGoldTint = Color(0xFF2A200C)

val StreetCrimson = Color(0xFFD9261C)
val StreetCrimsonDark = Color(0xFF8C140E)
val StreetCrimsonTint = Color(0xFF2A1112)

val OnlineGreen = Color(0xFF22C55E)
val OnlineGreenTint = Color(0xFF0E2618)

val AccentViolet = Color(0xFFAD6DED)
val AccentVioletTint = Color(0xFF221633)

val AccentCyan = Color(0xFF38BDF8)
val AccentCyanTint = Color(0xFF0E2533)

val AccentOrange = Color(0xFFFF7A1A)
val AccentOrangeTint = Color(0xFF2E1A0D)

val TextPrimary = Color(0xFFF6F4EE)
val TextSecondary = Color(0xFF9E9A92)
val TextOnGold = Color(0xFF0E0B04)

fun categoryAccentColor(key: String): Color = when (key) {
    PropertyCategories.HOUSE -> BrandGold
    PropertyCategories.GARDEN -> OnlineGreen
    PropertyCategories.APARTMENT -> AccentCyan
    PropertyCategories.GARAGE -> AccentOrange
    PropertyCategories.BUSINESS -> AccentViolet
    else -> BrandGold
}

fun categoryTintColor(key: String): Color = when (key) {
    PropertyCategories.HOUSE -> BrandGoldTint
    PropertyCategories.GARDEN -> OnlineGreenTint
    PropertyCategories.APARTMENT -> AccentCyanTint
    PropertyCategories.GARAGE -> AccentOrangeTint
    PropertyCategories.BUSINESS -> AccentVioletTint
    else -> BrandGoldTint
}
