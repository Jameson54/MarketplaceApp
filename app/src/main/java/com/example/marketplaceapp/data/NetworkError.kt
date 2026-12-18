package com.example.marketplaceapp.data

import com.google.gson.JsonParser
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun Throwable.toUserMessage(fallback: String = "Не удалось получить данные"): String = when (this) {
    is UnknownHostException -> "Нет подключения к интернету"
    is SocketTimeoutException -> "Сервер не отвечает. Попробуйте позже"
    is IOException -> "Проблема с сетью. Проверьте подключение"
    else -> message?.takeIf { it.isNotBlank() } ?: fallback
}

fun parseServerErrorMessage(rawBody: String?, fallback: String): String {
    if (rawBody.isNullOrBlank()) return fallback
    return try {
        val obj = JsonParser.parseString(rawBody).asJsonObject
        obj.get("error")?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }
            ?: obj.get("message")?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }
            ?: fallback
    } catch (_: Exception) {
        fallback
    }
}
