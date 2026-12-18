package com.example.marketplaceapp.util

import org.junit.Assert.assertEquals
import org.junit.Test

class PriceFormatterTest {

    @Test
    fun formatDoubleDoesNotMultiplyByTen() {
        assertEquals("100.000", PriceFormatter.format(100000.0))
        assertEquals("100.000 ₽", PriceFormatter.display(100000.0))
        assertEquals("250.000 ₽", PriceFormatter.formatDisplayOrPrice(null, 250000.0))
    }

    @Test
    fun formatEmptyAndZeroProducesZeroRuble() {
        assertEquals("", PriceFormatter.format(""))
        assertEquals("", PriceFormatter.format("000"))
        assertEquals("0 ₽", PriceFormatter.display(""))
        assertEquals("0 ₽", PriceFormatter.display("0"))
        assertEquals("0 ₽", PriceFormatter.formatDisplayOrPrice(null, null))
    }

    @Test
    fun formatAndParseLargePrice() {
        assertEquals("100.000.000", PriceFormatter.format("100000000"))
        assertEquals("100.000.000 ₽", PriceFormatter.formatDisplayOrPrice("100.000.000 ₽", 1.0))
        assertEquals(1_250_000.0, PriceFormatter.parse("1.250.000"), 0.001)
    }
}
