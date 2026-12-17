package com.marketplace.backend.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.io.File
import java.util.UUID

@RestController
@RequestMapping("/api/media")
class MediaController {

    @PostMapping("/upload")
    fun uploadMedia(
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<Any> {
        return try {
            if (file.isEmpty) {
                return ResponseEntity.badRequest().body(mapOf("error" to "Файл пуст"))
            }
            if (file.size > 50 * 1024 * 1024) {
                return ResponseEntity.badRequest().body(mapOf("error" to "Файл больше 50 МБ"))
            }

            val contentType = file.contentType ?: "unknown"
            val type = when {
                contentType.startsWith("image/") -> "photo"
                contentType.startsWith("video/") -> "video"
                else -> return ResponseEntity.badRequest().body(mapOf("error" to "Неподдерживаемый формат"))
            }

            val uploadDir = File(
                File(System.getProperty("user.dir"), "uploads"), "media"
            ).apply { mkdirs() }

            val ext = file.originalFilename?.substringAfterLast('.', "jpg") ?: "jpg"
            val fileName = "${UUID.randomUUID()}.$ext"
            val filePath = File(uploadDir, fileName)

            file.inputStream.use { input ->
                filePath.outputStream().use { output -> input.copyTo(output) }
            }

            ResponseEntity.ok(mapOf(
                "url" to "/uploads/media/$fileName",
                "type" to type
            ))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("error" to "Ошибка: ${e.message}"))
        }
    }
}
