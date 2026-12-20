package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.auth.InMemorySettingsDao
import com.example.marketplaceapp.auth.InMemoryUserDao
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.local.UserEntity
import com.example.marketplaceapp.data.model.*
import com.example.marketplaceapp.util.HashUtils
import kotlinx.coroutines.test.runTest
import okhttp3.MultipartBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class SettingsRepositoryTest {

    @Test
    fun offlinePasswordChangeReturnsErrorAndDoesNotOverwriteLocalHash() = runTest {
        val userDao = InMemoryUserDao()
        val settingsDao = InMemorySettingsDao()
        val originalHash = HashUtils.sha256("oldpass123")
        userDao.upsert(
            UserEntity(
                userId = 1L,
                login = "player1",
                nickname = "Player",
                phone = "555-1234",
                vkLink = null,
                discord = null,
                servers = "01",
                passwordHash = originalHash,
                passwordChangedAt = null
            )
        )

        val repo = SettingsRepository(OfflinePasswordApi(), userDao, settingsDao)
        val result = repo.changePassword(userId = 1L, newPassword = "newpass456", oldPassword = "oldpass123")

        assertTrue(result is Result.Error)
        assertEquals(originalHash, userDao.getPasswordHash(1L))
    }
}

private class OfflinePasswordApi : ApiService {
    override suspend fun changePassword(userId: Long, request: ChangePasswordRequest): Response<AuthResponse> {
        throw IOException("No network")
    }

    override suspend fun register(request: RegisterUserRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun login(request: LoginRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun getUser(userId: Long): Response<UserDto> = error("not stubbed")
    override suspend fun updateUser(userId: Long, request: UpdateUserRequest): Response<UserDto> = error("not stubbed")
    override suspend fun uploadAvatar(userId: Long, file: MultipartBody.Part): Response<UserDto> = error("not stubbed")
    override suspend fun uploadMedia(file: MultipartBody.Part): Response<MediaUploadResponse> = error("not stubbed")
    override suspend fun createListing(request: CreateListingRequest): Response<ListingDto> = error("not stubbed")
    override suspend fun getUserListings(userId: Long): Response<List<ListingDto>> = error("not stubbed")
    override suspend fun getServerListings(server: String, category: String): Response<List<ListingDto>> = error("not stubbed")
    override suspend fun recordListingView(id: Long, userId: Long): Response<Map<String, Long>> = error("not stubbed")
    override suspend fun deleteListing(id: Long): Response<Void> = error("not stubbed")
    override suspend fun getChatMessages(server: String, userId: Long?): Response<List<ChatMessageDto>> = error("not stubbed")
    override suspend fun sendChatMessage(request: ChatMessageDto): Response<ChatMessageDto> = error("not stubbed")
}
