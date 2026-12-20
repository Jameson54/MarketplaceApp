package com.example.marketplaceapp.util

import com.example.marketplaceapp.BuildConfig

/**
 * Централизованно собирает абсолютный URL для медиафайлов и аватаров
 * на основе BuildConfig.BASE_URL, чтобы UI-слой не зависел от RetrofitClient.
 */
object MediaUrlResolver {
    fun resolve(rawPath: String?, version: Long = 0L): String? {
        val cleaned = rawPath?.takeIf { it.isNotBlank() } ?: return null
        val url = if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
            cleaned
        } else {
            "${BuildConfig.BASE_URL}${cleaned.trimStart('/')}"
        }
        return if (version > 0L) "$url?v=$version" else url
    }
}
