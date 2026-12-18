package com.example.marketplaceapp.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private const val ISO_PATTERN = "yyyy-MM-dd'T'HH:mm:ss"

    /**
     * Парсит timestamp с сервера: поддерживает как epoch millis строкой,
     * так и ISO-8601 LocalDateTime (например, "2026-12-18T12:00:00.123456").
     */
    fun parseServerTimestamp(value: String?): Long? {
        if (value.isNullOrBlank()) return null
        value.toLongOrNull()?.let { return it }
        return try {
            val normalized = value.substringBefore('.').take(19)
            SimpleDateFormat(ISO_PATTERN, Locale.US).parse(normalized)?.time
        } catch (_: Exception) {
            null
        }
    }

    fun nowIso(): String =
        SimpleDateFormat(ISO_PATTERN, Locale.US).format(Date())
}
