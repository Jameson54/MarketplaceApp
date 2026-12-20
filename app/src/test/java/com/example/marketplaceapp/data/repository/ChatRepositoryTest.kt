package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.local.ChatDao
import com.example.marketplaceapp.data.local.ChatMessageEntity
import com.example.marketplaceapp.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import okhttp3.MultipartBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ChatRepositoryTest {

    @Test
    fun emptyServerResponseClearsSyncedMessagesButKeepsUnsyncedLocalOnes() = runTest {
        val dao = FakeChatDao()
        val api = FakeChatApi()
        val repo = ChatRepository(api, dao)

        // В Room есть одно синхронизированное сообщение и одно локальное офлайн-сообщение
        dao.insert(
            ChatMessageEntity(
                id = 100L, server = "01", userId = 1L, senderNickname = "A",
                text = "Старое серверное", timestamp = 1000L, isMine = false, isSynced = true
            )
        )
        dao.insert(
            ChatMessageEntity(
                id = -10L, server = "01", userId = 2L, senderNickname = "B",
                text = "Локальное офлайн", timestamp = 2000L, isMine = true, isSynced = false
            )
        )

        // При отправке pending-сообщений сеть ещё падает, а getChatMessages возвращает пустой список
        api.failSend = true
        api.remoteMessages = emptyList()

        val result = repo.refreshMessages("01", userId = 2L)
        assertTrue(result is Result.Success)

        val cached = dao.getMessages("01")
        assertEquals(listOf(-10L), cached.map { it.id })
    }
}

private class FakeChatDao : ChatDao {
    private val items = MutableStateFlow<List<ChatMessageEntity>>(emptyList())

    override fun observeMessages(server: String): Flow<List<ChatMessageEntity>> =
        items.map { list -> list.filter { it.server == server } }

    override suspend fun getMessages(server: String): List<ChatMessageEntity> =
        items.value.filter { it.server == server }

    override suspend fun getUnsynced(server: String): List<ChatMessageEntity> =
        items.value.filter { it.server == server && !it.isSynced }

    override suspend fun deleteById(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }

    override suspend fun upsertAll(messages: List<ChatMessageEntity>) {
        val byId = items.value.associateBy { it.id }.toMutableMap()
        messages.forEach { byId[it.id] = it }
        items.value = byId.values.toList()
    }

    override suspend fun insert(message: ChatMessageEntity): Long {
        upsertAll(listOf(message))
        return message.id
    }

    override suspend fun deleteSyncedForServer(server: String) {
        items.value = items.value.filterNot { it.server == server && it.isSynced }
    }
}

private class FakeChatApi : ApiService {
    var remoteMessages: List<ChatMessageDto> = emptyList()
    var failSend: Boolean = false

    override suspend fun getChatMessages(server: String, userId: Long?): Response<List<ChatMessageDto>> =
        Response.success(remoteMessages)

    override suspend fun sendChatMessage(request: ChatMessageDto): Response<ChatMessageDto> {
        if (failSend) throw IOException("Offline")
        return Response.success(request.copy(id = 999L, isSynced = true))
    }

    override suspend fun register(request: RegisterUserRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun login(request: LoginRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun changePassword(userId: Long, request: ChangePasswordRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun getUser(userId: Long): Response<UserDto> = error("not stubbed")
    override suspend fun updateUser(userId: Long, request: UpdateUserRequest): Response<UserDto> = error("not stubbed")
    override suspend fun uploadAvatar(userId: Long, file: MultipartBody.Part): Response<UserDto> = error("not stubbed")
    override suspend fun uploadMedia(file: MultipartBody.Part): Response<MediaUploadResponse> = error("not stubbed")
    override suspend fun createListing(request: CreateListingRequest): Response<ListingDto> = error("not stubbed")
    override suspend fun getUserListings(userId: Long): Response<List<ListingDto>> = error("not stubbed")
    override suspend fun getServerListings(server: String, category: String): Response<List<ListingDto>> = error("not stubbed")
    override suspend fun recordListingView(id: Long, userId: Long): Response<Map<String, Long>> = error("not stubbed")
    override suspend fun deleteListing(id: Long): Response<Void> = error("not stubbed")
}
