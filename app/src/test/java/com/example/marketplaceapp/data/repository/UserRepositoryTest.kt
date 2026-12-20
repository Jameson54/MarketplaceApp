package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.auth.InMemoryUserDao
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.local.UserEntity
import com.example.marketplaceapp.data.model.*
import kotlinx.coroutines.test.runTest
import okhttp3.MultipartBody
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class UserRepositoryTest {

    @Test
    fun emptyVkAndDiscordStringsClearExistingContacts() = runTest {
        val userDao = InMemoryUserDao()
        val listingDao = FakeListingDao()
        val metaDao = FakeCacheMetaDao()
        userDao.upsert(
            UserEntity(
                userId = 5L,
                login = "player5",
                nickname = "OldNick",
                phone = "111-222",
                vkLink = "https://vk.com/old",
                discord = "old#1234",
                servers = "01"
            )
        )

        val api = EchoUpdateUserApi()
        val repo = UserRepository(api, userDao, listingDao, metaDao)

        val result = repo.updateUser(
            userId = 5L,
            request = UpdateUserRequest(
                nickname = "NewNick",
                phone = "111-222",
                vkLink = "",
                discord = "",
                servers = "01,02"
            )
        )

        assertTrue(result is Result.Success)
        val saved = userDao.getUser(5L)
        assertNull(saved?.vkLink)
        assertNull(saved?.discord)
    }
}

private class EchoUpdateUserApi : ApiService {
    override suspend fun updateUser(userId: Long, request: UpdateUserRequest): Response<UserDto> {
        return Response.success(
            UserDto(
                userId = userId,
                login = "player5",
                nickname = request.nickname,
                phone = request.phone,
                vkLink = request.vkLink?.ifBlank { null },
                discord = request.discord?.ifBlank { null },
                servers = request.servers.orEmpty(),
                registrationDate = "2026-12-18T12:00:00"
            )
        )
    }

    override suspend fun register(request: RegisterUserRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun login(request: LoginRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun changePassword(userId: Long, request: ChangePasswordRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun getUser(userId: Long): Response<UserDto> = error("not stubbed")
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
