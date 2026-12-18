package com.example.marketplaceapp.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DateUtilsTest {

    @Test
    fun parsesNumericMillis() {
        assertEquals(1_700_000_000_000L, DateUtils.parseServerTimestamp("1700000000000"))
    }

    @Test
    fun parsesIsoLocalDateTimeWithAndWithoutFractions() {
        assertNotNull(DateUtils.parseServerTimestamp("2026-12-18T12:00:00"))
        assertNotNull(DateUtils.parseServerTimestamp("2026-12-18T12:00:00.123456"))
    }

    @Test
    fun returnsNullForBlankOrInvalidInput() {
        assertNull(DateUtils.parseServerTimestamp(null))
        assertNull(DateUtils.parseServerTimestamp(""))
        assertNull(DateUtils.parseServerTimestamp("not-a-date"))
    }
}
