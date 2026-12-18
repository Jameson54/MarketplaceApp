package com.example.marketplaceapp.util

import kotlin.math.roundToLong

object PriceFormatter {

    fun format(input: String): String {
        val digits = input.filter { it.isDigit() }.trimStart('0')
        if (digits.isEmpty()) return ""
        return digits.reversed().chunked(3).joinToString(".").reversed()
    }

    fun format(price: Double): String {
        val whole = price.roundToLong().coerceAtLeast(0L)
        if (whole == 0L) return "0"
        return whole.toString().reversed().chunked(3).joinToString(".").reversed()
    }

    fun parse(input: String): Double =
        input.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0

    fun display(input: String): String {
        val formatted = format(input)
        return if (formatted.isEmpty()) "0 ₽" else "$formatted ₽"
    }

    fun display(price: Double): String = "${format(price)} ₽"

    /**
     * Безопасно выбирает отображение цены: если есть priceDisplay — форматирует его,
     * иначе форматирует Double-цену без превращения ".0" в лишний ноль.
     */
    fun formatDisplayOrPrice(priceDisplay: String?, price: Double?): String {
        if (!priceDisplay.isNullOrBlank()) {
            return display(priceDisplay)
        }
        if (price != null) {
            return display(price)
        }
        return "0 ₽"
    }
}
