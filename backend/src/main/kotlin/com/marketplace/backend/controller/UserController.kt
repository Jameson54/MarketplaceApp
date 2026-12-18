package com.marketplace.backend.controller

import com.marketplace.backend.dto.UpdateProfileRequest
import com.marketplace.backend.dto.UpdateUserRequest
import com.marketplace.backend.dto.UserDto
import com.marketplace.backend.service.UserService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
class UserController(private val userService: UserService) {

    @GetMapping("/{userId}")
    fun getUser(@PathVariable userId: Long): ResponseEntity<UserDto> {
        val user = userService.getUserById(userId)
        return if (user != null) ResponseEntity.ok(user)
        else ResponseEntity.notFound().build()
    }

    @GetMapping("/{userId}/exists")
    fun isRegistered(@PathVariable userId: Long): ResponseEntity<Boolean> {
        return ResponseEntity.ok(userService.isRegistered(userId))
    }

    @PutMapping("/{userId}")
    fun updateUser(
        @PathVariable userId: Long,
        @RequestBody request: UpdateUserRequest
    ): ResponseEntity<Any> {
        val (updated, error) = userService.updateUser(userId, request)
        return if (updated != null) ResponseEntity.ok(updated)
        else ResponseEntity.badRequest().body(mapOf("error" to (error ?: "Не удалось обновить профиль")))
    }

    @PutMapping("/{userId}/profile")
    fun updateProfile(
        @PathVariable userId: Long,
        @RequestBody request: UpdateProfileRequest
    ): ResponseEntity<Any> {
        val (user, error) = userService.updateProfileWithLimit(userId, request)
        return if (user != null) ResponseEntity.ok(user)
        else ResponseEntity.badRequest().body(mapOf("error" to error))
    }

    @PostMapping("/{userId}/avatar")
    fun uploadAvatar(
        @PathVariable userId: Long,
        @RequestParam("file") file: org.springframework.web.multipart.MultipartFile
    ): ResponseEntity<Any> {
        return try {

            if (file.isEmpty) {
                return ResponseEntity.badRequest().body(mapOf("error" to "Файл пуст"))
            }
            if (file.size > 5 * 1024 * 1024) {
                return ResponseEntity.badRequest().body(mapOf("error" to "Файл больше 5 МБ"))
            }

            val uploadDir = java.io.File(
                java.io.File(System.getProperty("user.dir"), "uploads"), "avatars"
            ).apply { mkdirs() }

            val fileName = "$userId.jpg"
            val filePath = java.io.File(uploadDir, fileName)
            file.inputStream.use { input ->
                filePath.outputStream().use { output -> input.copyTo(output) }
            }

            val avatarUrl = "/uploads/avatars/$fileName"
            val user = userService.updateAvatar(userId, avatarUrl)
            if (user != null) {
                ResponseEntity.ok(user)
            } else {
                ResponseEntity.notFound().build()
            }
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("error" to "Ошибка загрузки: ${e.message}"))
        }
    }
}
