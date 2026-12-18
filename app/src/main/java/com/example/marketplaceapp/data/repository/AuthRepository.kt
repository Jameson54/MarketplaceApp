package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.local.UserDao
import com.example.marketplaceapp.data.local.toEntity
import com.example.marketplaceapp.data.model.AuthResponse
import com.example.marketplaceapp.data.model.LoginRequest
import com.example.marketplaceapp.data.model.RegisterUserRequest
import com.example.marketplaceapp.data.parseServerErrorMessage
import com.example.marketplaceapp.util.DateUtils
import com.example.marketplaceapp.util.HashUtils
import kotlinx.coroutines.CancellationException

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
                    // Не выставляем passwordChangedAt при регистрации, если сервер вернул null —
                    // иначе новый пользователь будет заблокирован от смены пароля на 14 дней.
                    val changedAt = DateUtils.parseServerTimestamp(user.lastPasswordChange)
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
                val message = parseServerErrorMessage(
                    response.errorBody()?.string(),
                    "Ошибка регистрации: ${response.code()}"
                )
                Result.Error(message, response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error("Нет соединения с сервером. Для регистрации нужен интернет.")
        }
    }

    suspend fun login(login: String, password: String): Result<AuthResponse> {
        val normalizedLogin = login.trim()
        val hash = HashUtils.sha256(password)

        val local = userDao.getUserByLogin(normalizedLogin)

        return try {
            val response = api.login(LoginRequest(normalizedLogin, password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                if (body.success && body.user != null) {
                    val user = body.user
                    val changedAt = DateUtils.parseServerTimestamp(user.lastPasswordChange)
                        ?: local?.passwordChangedAt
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
                val message = parseServerErrorMessage(
                    response.errorBody()?.string(),
                    "Неверный логин или пароль"
                )
                Result.Error(message, response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Офлайн-вход по сохранённому хешу пароля при отсутствии соединения с сервером
            if (local?.passwordHash == hash) {
                settingsRepository.logLogin(local.userId)
                Result.Success(AuthResponse(true, "Вход выполнен (офлайн)", local.toDto()))
            } else {
                Result.Error(if (local == null) "Нет соединения с сервером" else "Неверный пароль")
            }
        }
    }
}
