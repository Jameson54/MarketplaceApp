package com.marketplace.backend.dto

data class UserDto(
    val userId: Long?,
    val login: String,
    val nickname: String?,
    val phone: String?,
    val vkLink: String?,
    val discord: String?,
    val servers: String,
    val registrationDate: String,
    val avatarUrl: String? = null,
    val lastProfileUpdate: String? = null,
    val lastPasswordChange: String? = null
)

data class RegisterUserRequest(
    val login: String,
    val password: String,
    val nickname: String,
    val phone: String,
    val vkLink: String? = null,
    val discord: String? = null,
    val servers: String
)

data class LoginRequest(
    val login: String,
    val password: String
)

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val user: UserDto? = null
)

data class UpdateProfileRequest(
    val nickname: String?,
    val phone: String?,
    val vkLink: String?,
    val discord: String?
)

data class ChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String
)

data class UpdateUserRequest(
    val nickname: String?,
    val phone: String?,
    val vkLink: String?,
    val discord: String?,
    val servers: String?
)
