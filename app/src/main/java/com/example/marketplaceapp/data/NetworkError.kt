package com.example.marketplaceapp.data

import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun Throwable.toUserMessage(fallback: String = "Не удалось получить данные"): String = when (this) {
    is UnknownHostException -> "Нет подключения к интернету"
    is SocketTimeoutException -> "Сервер не отвечает. Попробуйте позже"
    is IOException -> "Проблема с сетью. Проверьте подключение"
    else -> message?.takeIf { it.isNotBlank() } ?: fallback
}
