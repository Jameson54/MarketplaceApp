package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.local.UserDao
import com.example.marketplaceapp.data.local.toEntity
import com.example.marketplaceapp.data.model.AuthResponse
import com.example.marketplaceapp.data.model.LoginRequest
import com.example.marketplaceapp.data.model.RegisterUserRequest
import com.example.marketplaceapp.util.HashUtils
import java.text.SimpleDateFormat
import java.util.Locale

class AuthRepository(
    private val api: ApiService,
    private val userDao: UserDao,
    private val settingsRepository: SettingsRepository
) {

    suspend fun registerUser(request: RegisterUserRequest): Result<AuthResponse> {
        return try {
            val response = api.register(request)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                if (body.success && body.user != null) {
                    val user = body.user
                    val hash = HashUtils.sha256(request.password)
                    val changedAt = System.currentTimeMillis()
                    if (user.userId != null) {
                        userDao.upsert(
                            user.toEntity(
                                passwordHash = hash,
                                passwordChangedAt = changedAt,
                                isSynced = true
                            )
                        )
                        settingsRepository.logLogin(user.userId)
                    }
                    Result.Success(body)
                } else {
                    Result.Error(body.message)
                }
            } else {
                Result.Error("Ошибка регистрации: ${response.code()}", response.code())
            }
        } catch (e: Exception) {
            Result.Error("Нет соединения с сервером. Для регистрации нужен интернет.")
        }
    }

    suspend fun login(login: String, password: String): Result<AuthResponse> {
        val normalizedLogin = login.trim()
        val hash = HashUtils.sha256(password)

        val local = userDao.getUserByLogin(normalizedLogin)
        if (local?.passwordHash == hash) {
            settingsRepository.logLogin(local.userId)
            return Result.Success(AuthResponse(true, "Вход выполнен", local.toDto()))
        }

        return try {
            val response = api.login(LoginRequest(normalizedLogin, password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                if (body.success && body.user != null) {
                    val user = body.user
                    val changedAt = parseServerTimestamp(user.lastPasswordChange)
                        ?: System.currentTimeMillis()
                    if (user.userId != null) {
                        userDao.upsert(
                            user.toEntity(
                                passwordHash = hash,
                                passwordChangedAt = changedAt,
                                isSynced = true
                            )
                        )
                        settingsRepository.logLogin(user.userId)
                    }
                    Result.Success(body)
                } else {
                    Result.Error(body.message)
                }
            } else {
                Result.Error("Неверный логин или пароль", response.code())
            }
        } catch (e: Exception) {
            Result.Error(if (local == null) "Нет соединения с сервером" else "Неверный пароль")
        }
    }

    private fun parseServerTimestamp(value: String?): Long? {
        if (value.isNullOrBlank()) return null
        return try {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                .parse(value.substringBefore('.').take(19))?.time
        } catch (e: Exception) {
            null
        }
    }
}
