package com.example.marketplaceapp.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private const val ISO_PATTERN = "yyyy-MM-dd'T'HH:mm:ss"
    private const val TIME_PATTERN = "HH:mm"
    private const val DATE_PATTERN = "dd.MM.yyyy"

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

    fun formatTime(timestamp: Long): String =
        SimpleDateFormat(TIME_PATTERN, Locale.getDefault()).format(Date(timestamp))

    fun formatDate(timestamp: Long): String =
        SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(Date(timestamp))
}
