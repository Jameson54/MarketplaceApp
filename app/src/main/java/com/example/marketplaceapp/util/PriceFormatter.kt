package com.example.marketplaceapp.util

object PriceFormatter {

    fun format(input: String): String {
        val digits = input.filter { it.isDigit() }.trimStart('0')
        if (digits.isEmpty()) return ""
        return digits.reversed().chunked(3).joinToString(".").reversed()
    }

    fun parse(input: String): Double =
        input.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0

    fun display(input: String): String = "${format(input)} ₽"
}
