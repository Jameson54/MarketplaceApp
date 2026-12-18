package com.example.marketplaceapp.data.model

data class PropertyCategory(
    val key: String,
    val label: String
)

object PropertyCategories {
    const val HOUSE = "дом"
    const val GARDEN = "огород"
    const val APARTMENT = "квартира"
    const val GARAGE = "гараж"
    const val BUSINESS = "бизнес"

    val all: List<PropertyCategory> = listOf(
        PropertyCategory(HOUSE, "Дом"),
        PropertyCategory(GARDEN, "Огород"),
        PropertyCategory(APARTMENT, "Квартира"),
        PropertyCategory(GARAGE, "Гараж"),
        PropertyCategory(BUSINESS, "Бизнес")
    )

    fun label(key: String): String = all.firstOrNull { it.key == key }?.label ?: key

    fun display(key: String): String = label(key)
}
