package com.marketplace.backend.service

import com.marketplace.backend.dto.UpdateProfileRequest
import com.marketplace.backend.dto.UpdateUserRequest
import com.marketplace.backend.dto.UserDto
import com.marketplace.backend.entity.User
import com.marketplace.backend.repository.UserRepository
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class UserService(private val userRepository: UserRepository) {

    fun getUserById(userId: Long): UserDto? {
        return userRepository.findById(userId).orElse(null)?.let { toDto(it) }
    }

    fun isRegistered(userId: Long): Boolean {
        return userRepository.existsById(userId)
    }

    fun updateUser(userId: Long, request: UpdateUserRequest): Pair<UserDto?, String?> {
        val user = userRepository.findById(userId).orElse(null)
            ?: return null to "Пользователь не найден"

        user.lastProfileUpdate?.let { lastUpdate ->
            val daysSince = Duration.between(lastUpdate, LocalDateTime.now()).toDays()
            if (daysSince < PROFILE_UPDATE_COOLDOWN_DAYS) {
                val daysLeft = PROFILE_UPDATE_COOLDOWN_DAYS - daysSince
                return null to "Следующее изменение профиля возможно через $daysLeft дн."
            }
        }

        request.nickname?.let { user.nickname = it }
        request.phone?.let { user.phone = it }
        request.vkLink?.let { user.vkLink = it.ifBlank { null } }
        request.discord?.let { user.discord = it.ifBlank { null } }
        request.servers?.let { user.servers = it }
        user.lastProfileUpdate = LocalDateTime.now()

        val updated = userRepository.save(user)
        return toDto(updated) to null
    }

    fun updateProfileWithLimit(userId: Long, request: UpdateProfileRequest): Pair<UserDto?, String?> {
        val user = userRepository.findById(userId).orElse(null)
            ?: return null to "Пользователь не найден"

        user.lastProfileUpdate?.let { lastUpdate ->
            val daysSince = Duration.between(lastUpdate, LocalDateTime.now()).toDays()
            if (daysSince < PROFILE_UPDATE_COOLDOWN_DAYS) {
                val daysLeft = PROFILE_UPDATE_COOLDOWN_DAYS - daysSince
                return null to "Следующее изменение возможно через $daysLeft дн."
            }
        }

        request.nickname?.let { user.nickname = it }
        request.phone?.let { user.phone = it }
        request.vkLink?.let { user.vkLink = it }
        request.discord?.let { user.discord = it }

        user.lastProfileUpdate = LocalDateTime.now()

        val updated = userRepository.save(user)
        return toDto(updated) to null
    }

    fun updateAvatar(userId: Long, avatarUrl: String): UserDto? {
        val user = userRepository.findById(userId).orElse(null) ?: return null
        user.avatarUrl = avatarUrl
        val updated = userRepository.save(user)
        return toDto(updated)
    }

    fun toDto(user: User): UserDto {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
        return UserDto(
            userId = user.userId,
            login = user.login,
            nickname = user.nickname,
            phone = user.phone,
            vkLink = user.vkLink,
            discord = user.discord,
            servers = user.servers,
            registrationDate = user.registrationDate.format(formatter),
            avatarUrl = user.avatarUrl,
            lastProfileUpdate = user.lastProfileUpdate?.format(formatter),
            lastPasswordChange = user.lastPasswordChange?.format(formatter)
        )
    }

    companion object {
        private const val PROFILE_UPDATE_COOLDOWN_DAYS = 14L
    }
}
