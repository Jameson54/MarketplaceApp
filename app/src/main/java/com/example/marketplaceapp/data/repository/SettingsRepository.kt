package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.local.AppSettingEntity
import com.example.marketplaceapp.data.local.SettingsDao
import com.example.marketplaceapp.data.local.UserDao
import com.example.marketplaceapp.data.model.ChangePasswordRequest
import com.example.marketplaceapp.data.parseServerErrorMessage
import com.example.marketplaceapp.data.toUserMessage
import com.example.marketplaceapp.util.HashUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.concurrent.TimeUnit

class SettingsRepository(
    private val api: ApiService,
    private val userDao: UserDao,
    private val settingsDao: SettingsDao,
    private val eventLogger: AppEventLogger
) {
    companion object {
        const val PASSWORD_COOLDOWN_DAYS: Int = 14
        const val MIN_PASSWORD_LENGTH: Int = 6
        private const val KEY_LAST_PASSWORD_CHANGE = "last_password_change"

        private fun key(userId: Long) = "${KEY_LAST_PASSWORD_CHANGE}_$userId"
    }

    suspend fun getLastPasswordChange(userId: Long): Long? =
        settingsDao.getValue(key(userId))?.toLongOrNull()
            ?: userDao.getUser(userId)?.passwordChangedAt

    fun observePasswordState(userId: Long): Flow<Long?> =
        userDao.observeUser(userId).map { it?.passwordChangedAt }

    suspend fun canChangePassword(userId: Long): Boolean {
        val last = getLastPasswordChange(userId) ?: return true
        val elapsed = System.currentTimeMillis() - last
        return elapsed >= TimeUnit.DAYS.toMillis(PASSWORD_COOLDOWN_DAYS.toLong())
    }

    suspend fun daysUntilPasswordChange(userId: Long): Int {
        val last = getLastPasswordChange(userId) ?: return 0
        val remaining = TimeUnit.DAYS.toMillis(PASSWORD_COOLDOWN_DAYS.toLong()) -
            (System.currentTimeMillis() - last)
        if (remaining <= 0) return 0
        return (remaining / TimeUnit.DAYS.toMillis(1) + 1).toInt().coerceAtMost(PASSWORD_COOLDOWN_DAYS)
    }

    suspend fun hasPassword(userId: Long): Boolean =
        userDao.getPasswordHash(userId) != null

    suspend fun changePassword(
        userId: Long,
        newPassword: String,
        oldPassword: String = ""
    ): Result<Unit> {
        if (newPassword.length < MIN_PASSWORD_LENGTH) {
            return Result.Error("Пароль должен быть минимум $MIN_PASSWORD_LENGTH символов")
        }

        if (!canChangePassword(userId)) {
            return Result.Error(
                "Пароль можно менять раз в $PASSWORD_COOLDOWN_DAYS дней. " +
                    "Осталось ${daysUntilPasswordChange(userId)} дн."
            )
        }

        val currentHash = userDao.getPasswordHash(userId)
        if (currentHash != null) {
            if (oldPassword.isBlank()) return Result.Error("Введите текущий пароль")
            if (currentHash != HashUtils.sha256(oldPassword)) {
                return Result.Error("Неверный текущий пароль")
            }
        }

        val now = System.currentTimeMillis()
        val hash = HashUtils.sha256(newPassword)

        suspend fun persistLocal(isSynced: Boolean) {
            userDao.updatePassword(userId, hash, now, isSynced = isSynced)
            settingsDao.setValue(
                AppSettingEntity(key(userId), now.toString())
            )
        }

        return try {
            val response = api.changePassword(
                userId,
                ChangePasswordRequest(oldPassword = oldPassword, newPassword = newPassword)
            )
            val body = response.body()
            if (response.isSuccessful && (body == null || body.success)) {
                persistLocal(isSynced = true)
                eventLogger.log(userId, "password_changed")
                Result.Success(Unit)
            } else {
                val message = body?.message ?: parseServerErrorMessage(
                    response.errorBody()?.string(),
                    "Не удалось сменить пароль (${response.code()})"
                )
                Result.Error(message, response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            persistLocal(isSynced = false)
            eventLogger.log(userId, "password_changed_offline")
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.toUserMessage("Не удалось сменить пароль"))
        }
    }

    suspend fun logLogin(userId: Long) {
        eventLogger.log(userId, "login")
    }
}
