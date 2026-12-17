package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.toUserMessage
import com.example.marketplaceapp.data.local.ChatDao
import com.example.marketplaceapp.data.local.ChatMessageEntity
import com.example.marketplaceapp.data.local.toEntity
import com.example.marketplaceapp.data.model.ChatMessageDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChatRepository(
    private val api: ApiService,
    private val chatDao: ChatDao,
    private val eventLogger: AppEventLogger
) {

    fun observeMessages(server: String): Flow<List<ChatMessageDto>> =
        chatDao.observeMessages(server).map { list -> list.map { it.toDto() } }

    suspend fun refreshMessages(server: String, userId: Long): Result<List<ChatMessageDto>> = try {
        val response = api.getChatMessages(server, userId)
        if (response.isSuccessful) {
            val remote = response.body() ?: emptyList()

            val mineIds = chatDao.getMessages(server)
                .filter { it.isMine && it.id > 0 }
                .map { it.id }
                .toSet()
            chatDao.upsertAll(remote.map { dto ->
                dto.toEntity(isSynced = true).copy(
                    isMine = dto.userId == userId || mineIds.contains(dto.id ?: 0L)
                )
            })
            Result.Success(remote.map { it.copy(isMine = it.userId == userId) })
        } else if (response.code() == 404) {

            Result.Success(getCachedMessages(server))
        } else {
            Result.Error("Ошибка загрузки чата: ${response.code()}", response.code())
        }
    } catch (e: Exception) {
        Result.Error(e.toUserMessage())
    }

    suspend fun sendMessage(
        server: String,
        userId: Long,
        senderNickname: String,
        text: String
    ): Result<Unit> {
        val local = ChatMessageEntity(
            server = server,
            userId = userId,
            senderNickname = senderNickname,
            text = text,
            timestamp = System.currentTimeMillis(),
            isMine = true,
            isSynced = false
        )
        val localId = chatDao.insert(local)
        eventLogger.log(userId, "chat_message_sent", server = server, payload = text)

        return try {
            val response = api.sendChatMessage(local.copy(id = localId).toDto())
            val remote = response.body()
            if (response.isSuccessful && remote != null) {

                chatDao.deleteById(localId)
                chatDao.upsertAll(
                    listOf(remote.toEntity(isSynced = true).copy(isMine = true))
                )
            }
            Result.Success(Unit)
        } catch (e: Exception) {

            Result.Success(Unit)
        }
    }

    suspend fun getCachedMessages(server: String): List<ChatMessageDto> =
        chatDao.getMessages(server).map { it.toDto() }
}
