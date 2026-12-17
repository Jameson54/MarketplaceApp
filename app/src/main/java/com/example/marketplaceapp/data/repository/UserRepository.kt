package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.toUserMessage
import com.example.marketplaceapp.data.local.ListingDao
import com.example.marketplaceapp.data.local.UserDao
import com.example.marketplaceapp.data.local.toEntity
import com.example.marketplaceapp.data.model.ListingDto
import com.example.marketplaceapp.data.model.UpdateUserRequest
import com.example.marketplaceapp.data.model.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class UserRepository(
    private val api: ApiService,
    private val userDao: UserDao,
    private val listingDao: ListingDao,
    private val eventLogger: AppEventLogger
) {

    fun observeUser(userId: Long): Flow<UserDto?> =
        userDao.observeUser(userId).map { it?.toDto() }

    fun observeUserListings(userId: Long): Flow<List<ListingDto>> =
        listingDao.observeUserListings(userId).map { list -> list.map { it.toDto() } }

    suspend fun refreshUser(userId: Long): Result<UserDto> = try {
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
            Result.Success(dto)
        } else {
            Result.Error("Профиль не найден", response.code())
        }
    } catch (e: Exception) {
        Result.Error(e.toUserMessage())
    }

    suspend fun refreshUserListings(userId: Long): Result<List<ListingDto>> = try {
        val response = api.getUserListings(userId)
        if (response.isSuccessful) {
            val list = response.body() ?: emptyList()
            listingDao.upsertAll(list.map { it.toEntity() })
            Result.Success(list)
        } else {
            Result.Error("Ошибка загрузки: ${response.code()}", response.code())
        }
    } catch (e: Exception) {
        Result.Error(e.toUserMessage())
    }

    suspend fun getUser(userId: Long): Result<UserDto> {
        userDao.getUser(userId)?.let { return Result.Success(it.toDto()) }
        return refreshUser(userId)
    }

    suspend fun updateUser(userId: Long, request: UpdateUserRequest): Result<UserDto> {
        val old = userDao.getUser(userId)
        val current = old?.toDto() ?: UserDto(
            userId = userId, login = "", nickname = null,
            phone = null, vkLink = null, discord = null, servers = "", registrationDate = ""
        )
        val merged = current.copy(
            nickname = request.nickname ?: current.nickname,
            phone = request.phone ?: current.phone,
            vkLink = request.vkLink ?: current.vkLink,
            discord = request.discord ?: current.discord,
            servers = request.servers ?: current.servers
        )
        userDao.upsert(
            merged.toEntity(
                passwordHash = old?.passwordHash,
                passwordChangedAt = old?.passwordChangedAt,
                isSynced = false
            )
        )

        eventLogger.log(userId, "profile_update", payload = merged.servers)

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
                Result.Success(dto)
            } else {
                Result.Success(merged)
            }
        } catch (e: Exception) {
            Result.Success(merged)
        }
    }

    suspend fun uploadAvatar(userId: Long, file: File): Result<UserDto> {
        val old = userDao.getUser(userId)
        eventLogger.log(userId, "avatar_upload", payload = file.name)
        return try {
            val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("file", file.name, requestBody)
            val response = api.uploadAvatar(userId, part)
            val dto = response.body()
            if (response.isSuccessful && dto != null) {
                userDao.upsert(
                    dto.toEntity(
                        passwordHash = old?.passwordHash,
                        passwordChangedAt = old?.passwordChangedAt
                    )
                )
                Result.Success(dto)
            } else {
                Result.Error("Ошибка загрузки аватара: ${response.code()}", response.code())
            }
        } catch (e: Exception) {
            Result.Error(e.toUserMessage())
        }
    }
}
