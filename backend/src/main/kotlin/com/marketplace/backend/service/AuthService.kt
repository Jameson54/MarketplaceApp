package com.marketplace.backend.service

import com.marketplace.backend.dto.AuthResponse
import com.marketplace.backend.dto.ChangePasswordRequest
import com.marketplace.backend.dto.LoginRequest
import com.marketplace.backend.dto.RegisterUserRequest
import com.marketplace.backend.entity.User
import com.marketplace.backend.repository.UserRepository
import org.springframework.stereotype.Service
import java.security.MessageDigest
import java.time.Duration
import java.time.LocalDateTime

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val userService: UserService
) {

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun register(request: RegisterUserRequest): AuthResponse {
        val login = request.login.trim()
        if (login.length < MIN_LOGIN_LENGTH) {
            return AuthResponse(false, "Логин должен быть минимум $MIN_LOGIN_LENGTH символа")
        }
        if (!login.matches(Regex("^[A-Za-z0-9_.-]+$"))) {
            return AuthResponse(false, "Логин может содержать только латинские буквы, цифры, точку, дефис и _")
        }
        if (request.password.length < MIN_PASSWORD_LENGTH) {
            return AuthResponse(false, "Пароль должен быть минимум $MIN_PASSWORD_LENGTH символов")
        }
        if (request.nickname.isBlank() || request.phone.isBlank()) {
            return AuthResponse(false, "Заполните обязательные поля: ник и телефон")
        }
        if (userRepository.existsByLogin(login)) {
            return AuthResponse(false, "Этот логин уже занят")
        }

        val user = User(
            login = login,
            nickname = request.nickname.trim(),
            phone = request.phone.trim(),
            vkLink = request.vkLink?.takeIf { it.isNotBlank() },
            discord = request.discord?.takeIf { it.isNotBlank() },
            servers = request.servers,
            passwordHash = hashPassword(request.password)
        )
        val saved = userRepository.save(user)
        return AuthResponse(
            success = true,
            message = "Регистрация выполнена",
            user = userService.toDto(saved)
        )
    }

    fun login(request: LoginRequest): AuthResponse {
        val login = request.login.trim()
        if (login.isBlank() || request.password.isBlank()) {
            return AuthResponse(false, "Введите логин и пароль")
        }

        val user = userRepository.findByLogin(login)
            ?: return AuthResponse(false, "Неверный логин или пароль")

        if (user.passwordHash.isNullOrBlank() || user.passwordHash != hashPassword(request.password)) {
            return AuthResponse(false, "Неверный логин или пароль")
        }

        return AuthResponse(
            success = true,
            message = "Вход выполнен",
            user = userService.toDto(user)
        )
    }

    fun changePassword(userId: Long, request: ChangePasswordRequest): AuthResponse {
        val user = userRepository.findById(userId).orElse(null)
            ?: return AuthResponse(false, "Пользователь не найден")

        if (user.passwordHash.isNullOrBlank()) {
            return AuthResponse(false, "Пароль не установлен")
        }
        if (user.passwordHash != hashPassword(request.oldPassword)) {
            return AuthResponse(false, "Неверный текущий пароль")
        }
        if (request.newPassword.length < MIN_PASSWORD_LENGTH) {
            return AuthResponse(false, "Пароль минимум $MIN_PASSWORD_LENGTH символов")
        }

        user.lastPasswordChange?.let { lastChange ->
            val daysSince = Duration.between(lastChange, LocalDateTime.now()).toDays()
            if (daysSince < PASSWORD_CHANGE_COOLDOWN_DAYS) {
                return AuthResponse(
                    false,
                    "Смена пароля возможна через ${PASSWORD_CHANGE_COOLDOWN_DAYS - daysSince} дн."
                )
            }
        }

        user.passwordHash = hashPassword(request.newPassword)
        user.lastPasswordChange = LocalDateTime.now()
        userRepository.save(user)

        return AuthResponse(true, "Пароль изменён")
    }

    companion object {
        const val MIN_LOGIN_LENGTH = 3
        const val MIN_PASSWORD_LENGTH = 6
        const val PASSWORD_CHANGE_COOLDOWN_DAYS = 14L
    }
}
