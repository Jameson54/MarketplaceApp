package com.example.marketplaceapp.data.repository

import android.net.Uri
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.local.CacheMetaDao
import com.example.marketplaceapp.data.local.CacheMetaEntity
import com.example.marketplaceapp.data.local.ListingDao
import com.example.marketplaceapp.data.local.UserDao
import com.example.marketplaceapp.data.local.toEntity
import com.example.marketplaceapp.data.model.ListingDto
import com.example.marketplaceapp.data.model.UpdateUserRequest
import com.example.marketplaceapp.data.model.UserDto
import com.example.marketplaceapp.data.parseServerErrorMessage
import com.example.marketplaceapp.data.toUserMessage
import com.example.marketplaceapp.util.MediaFileHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class UserRepository(
    private val api: ApiService,
    private val userDao: UserDao,
    private val listingDao: ListingDao,
    private val cacheMetaDao: CacheMetaDao,
    private val mediaFileHelper: MediaFileHelper? = null
) {

    /**
     * Срабатывает, когда сервер сообщает, что текущего пользователя больше нет (404).
     * Нужно, чтобы приложение сбросило устаревшую сессию и вернуло экран входа,
     * а не показывало ложный офлайн-режим.
     */
    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()

    fun observeUser(userId: Long): Flow<UserDto?> =
        userDao.observeUser(userId).map { it?.toDto() }

    fun observeUserListings(userId: Long): Flow<List<ListingDto>> =
        listingDao.observeUserListings(userId).map { list -> list.map { it.toDto() } }

    suspend fun canUpdateProfile(userId: Long): Boolean {
        val last = userDao.getUser(userId)?.lastProfileUpdate ?: return true
        return System.currentTimeMillis() - last >= TimeUnit.DAYS.toMillis(PROFILE_COOLDOWN_DAYS)
    }

    suspend fun daysUntilProfileUpdate(userId: Long): Int {
        val last = userDao.getUser(userId)?.lastProfileUpdate ?: return 0
        val remaining = TimeUnit.DAYS.toMillis(PROFILE_COOLDOWN_DAYS) - (System.currentTimeMillis() - last)
        if (remaining <= 0) return 0
        return (remaining / TimeUnit.DAYS.toMillis(1) + 1).toInt().coerceAtMost(PROFILE_COOLDOWN_DAYS.toInt())
    }

    /**
     * Сначала доотправляем накопленные офлайн-изменения профиля, и только потом
     * проверяем свежесть кэша по TTL.
     */
    suspend fun refreshUser(userId: Long, force: Boolean = false): Result<UserDto> {
        val metaKey = userCacheKey(userId)
        val cached = userDao.getUser(userId)
        if (cached != null && !cached.isSynced) {
            syncPendingProfile(cached.toDto(), cached.passwordHash, cached.passwordChangedAt)
        }

        val currentCached = userDao.getUser(userId)
        if (!force && currentCached != null && currentCached.isSynced && isCacheFresh(metaKey)) {
            return Result.Success(currentCached.toDto())
        }

        return try {
            val response = api.getUser(userId)
            val dto = response.body()
            if (response.isSuccessful && dto != null) {
                val local = userDao.getUser(userId)
                userDao.upsert(
                    dto.toEntity(
                        passwordHash = local?.passwordHash,
                        passwordChangedAt = dto.passwordChangedAt ?: local?.passwordChangedAt,
                        isSynced = true
                    )
                )
                cacheMetaDao.upsert(CacheMetaEntity(metaKey, System.currentTimeMillis()))
                Result.Success(dto)
            } else {
                if (response.code() == 404) _sessionExpired.tryEmit(Unit)
                val message = parseServerErrorMessage(
                    response.errorBody()?.string(),
                    "Профиль не найден"
                )
                Result.Error(message, response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(e.toUserMessage())
        }
    }

    suspend fun refreshUserListings(userId: Long, force: Boolean = false): Result<List<ListingDto>> {
        val metaKey = userListingsCacheKey(userId)
        if (!force && isCacheFresh(metaKey)) {
            return Result.Success(listingDao.getUserListings(userId).map { it.toDto() })
        }

        return try {
            val response = api.getUserListings(userId)
            if (response.isSuccessful) {
                val list = response.body() ?: emptyList()
                listingDao.replaceSyncedUserListings(userId, list.map { it.toEntity(isSynced = true) })
                cacheMetaDao.upsert(CacheMetaEntity(metaKey, System.currentTimeMillis()))
                Result.Success(list)
            } else {
                if (response.code() == 404) _sessionExpired.tryEmit(Unit)
                val message = parseServerErrorMessage(
                    response.errorBody()?.string(),
                    "Ошибка загрузки: ${response.code()}"
                )
                Result.Error(message, response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(e.toUserMessage())
        }
    }

    suspend fun getUser(userId: Long): Result<UserDto> {
        userDao.getUser(userId)?.let { return Result.Success(it.toDto()) }
        return refreshUser(userId, force = true)
    }

    suspend fun updateUser(userId: Long, request: UpdateUserRequest): Result<UserDto> {
        if (!canUpdateProfile(userId)) {
            val daysLeft = daysUntilProfileUpdate(userId)
            return Result.Error("Профиль можно менять раз в $PROFILE_COOLDOWN_DAYS дней. Осталось $daysLeft дн.")
        }

        val old = userDao.getUser(userId)
        val now = System.currentTimeMillis()
        val current = old?.toDto() ?: UserDto(
            userId = userId,
            login = "",
            nickname = null,
            phone = null,
            vkLink = null,
            discord = null,
            servers = "",
            registrationDate = ""
        )
        val merged = current.copy(
            nickname = request.nickname ?: current.nickname,
            phone = request.phone ?: current.phone,
            vkLink = if (request.vkLink != null) request.vkLink.ifBlank { null } else current.vkLink,
            discord = if (request.discord != null) request.discord.ifBlank { null } else current.discord,
            servers = request.servers ?: current.servers,
            lastProfileUpdate = now.toString()
        )

        return try {
            val response = api.updateUser(userId, request)
            val dto = response.body()
            if (response.isSuccessful && dto != null) {
                userDao.upsert(
                    dto.toEntity(
                        passwordHash = old?.passwordHash,
                        passwordChangedAt = dto.passwordChangedAt ?: old?.passwordChangedAt,
                        isSynced = true
                    )
                )
                cacheMetaDao.upsert(CacheMetaEntity(userCacheKey(userId), now))
                Result.Success(dto)
            } else {
                if (response.code() == 404) _sessionExpired.tryEmit(Unit)
                val message = parseServerErrorMessage(
                    response.errorBody()?.string(),
                    "Не удалось обновить профиль (${response.code()})"
                )
                Result.Error(message, response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            userDao.upsert(
                merged.toEntity(
                    passwordHash = old?.passwordHash,
                    passwordChangedAt = old?.passwordChangedAt,
                    lastProfileUpdateMillis = now,
                    isSynced = false
                )
            )
            Result.Success(merged)
        } catch (e: Exception) {
            Result.Error(e.toUserMessage("Не удалось обновить профиль"))
        }
    }

    suspend fun uploadAvatar(userId: Long, uri: Uri): Result<UserDto> {
        val helper = mediaFileHelper ?: return Result.Error("Не удалось подготовить файл")
        val file = helper.copyUriToCache(uri, prefix = "avatar", mediaType = "photo")
            ?: return Result.Error("Не удалось прочитать изображение")
        return try {
            uploadAvatar(userId, file)
        } finally {
            file.delete()
        }
    }

    suspend fun uploadAvatar(userId: Long, file: File): Result<UserDto> {
        val old = userDao.getUser(userId)
        return try {
            val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("file", file.name, requestBody)
            val response = api.uploadAvatar(userId, part)
            val dto = response.body()
            if (response.isSuccessful && dto != null) {
                userDao.upsert(
                    dto.toEntity(
                        passwordHash = old?.passwordHash,
                        passwordChangedAt = old?.passwordChangedAt,
                        isSynced = true
                    )
                )
                cacheMetaDao.upsert(CacheMetaEntity(userCacheKey(userId), System.currentTimeMillis()))
                Result.Success(dto)
            } else {
                if (response.code() == 404) _sessionExpired.tryEmit(Unit)
                val message = parseServerErrorMessage(
                    response.errorBody()?.string(),
                    "Ошибка загрузки аватара: ${response.code()}"
                )
                Result.Error(message, response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(e.toUserMessage())
        }
    }

    private suspend fun syncPendingProfile(
        pending: UserDto,
        passwordHash: String?,
        passwordChangedAt: Long?
    ) {
        val userId = pending.userId ?: return
        try {
            val response = api.updateUser(
                userId,
                UpdateUserRequest(
                    nickname = pending.nickname,
                    phone = pending.phone,
                    vkLink = pending.vkLink.orEmpty(),
                    discord = pending.discord.orEmpty(),
                    servers = pending.servers
                )
            )
            val synced = response.body()
            if (response.isSuccessful && synced != null) {
                userDao.upsert(
                    synced.toEntity(
                        passwordHash = passwordHash,
                        passwordChangedAt = synced.passwordChangedAt ?: passwordChangedAt,
                        isSynced = true
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    private suspend fun isCacheFresh(key: String): Boolean {
        val updatedAt = cacheMetaDao.getUpdatedAt(key) ?: return false
        return System.currentTimeMillis() - updatedAt < CACHE_TTL_MS
    }

    companion object {
        const val PROFILE_COOLDOWN_DAYS = 14L
        private val CACHE_TTL_MS = TimeUnit.MINUTES.toMillis(2)
        private fun userCacheKey(userId: Long) = "user_$userId"
        private fun userListingsCacheKey(userId: Long) = "user_listings_$userId"
    }
}
