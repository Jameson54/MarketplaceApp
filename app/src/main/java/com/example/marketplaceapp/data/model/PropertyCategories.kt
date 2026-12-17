package com.example.marketplaceapp.data.model

data class PropertyCategory(
    val key: String,
    val label: String,
    val emoji: String
)

object PropertyCategories {
    const val HOUSE = "дом"
    const val GARDEN = "огород"
    const val APARTMENT = "квартира"
    const val GARAGE = "гараж"
    const val BUSINESS = "бизнес"

    val all: List<PropertyCategory> = listOf(
        PropertyCategory(HOUSE, "Дом", "🏠"),
        PropertyCategory(GARDEN, "Огород", "🌿"),
        PropertyCategory(APARTMENT, "Квартира", "🏢"),
        PropertyCategory(GARAGE, "Гараж", "🚗"),
        PropertyCategory(BUSINESS, "Бизнес", "💼")
    )

    fun label(key: String): String = all.firstOrNull { it.key == key }?.label ?: key

    fun emoji(key: String): String = all.firstOrNull { it.key == key }?.emoji ?: "📦"

    fun display(key: String): String = "${emoji(key)} ${label(key)}"
}
