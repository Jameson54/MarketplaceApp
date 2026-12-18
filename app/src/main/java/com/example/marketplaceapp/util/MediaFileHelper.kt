package com.example.marketplaceapp.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Инкапсулирует копирование медиафайлов из Android ContentResolver во временный кэш
 * на Dispatchers.IO, чтобы Composable-экраны не выполняли файловый I/O напрямую.
 */
class MediaFileHelper(context: Context) {
    private val appContext = context.applicationContext

    fun detectMediaType(uri: Uri): String? {
        val mime = appContext.contentResolver.getType(uri) ?: return null
        return when {
            mime.startsWith("image/") -> "photo"
            mime.startsWith("video/") -> "video"
            else -> null
        }
    }

    suspend fun copyUriToCache(uri: Uri, prefix: String, mediaType: String?): File? =
        withContext(Dispatchers.IO) {
            val extension = if (mediaType == "video") "mp4" else "jpg"
            val file = File(appContext.cacheDir, "${prefix}_${System.currentTimeMillis()}.$extension")
            try {
                val inputStream = appContext.contentResolver.openInputStream(uri) ?: return@withContext null
                inputStream.use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
                file
            } catch (_: Exception) {
                file.delete()
                null
            }
        }
}
