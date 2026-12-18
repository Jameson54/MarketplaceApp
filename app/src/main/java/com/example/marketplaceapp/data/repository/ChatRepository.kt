package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.local.ChatDao
import com.example.marketplaceapp.data.local.ChatMessageEntity
import com.example.marketplaceapp.data.local.toEntity
import com.example.marketplaceapp.data.model.ChatMessageDto
import com.example.marketplaceapp.data.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.concurrent.atomic.AtomicLong

class ChatRepository(
    private val api: ApiService,
    private val chatDao: ChatDao,
    private val eventLogger: AppEventLogger
) {

    fun observeMessages(server: String): Flow<List<ChatMessageDto>> =
        chatDao.observeMessages(server).map { list -> list.map { it.toDto() } }

    suspend fun refreshMessages(server: String, userId: Long): Result<List<ChatMessageDto>> {
        // Сначала пробуем доотправить сообщения, написанные в офлайне
        syncPendingMessages(server)

        return try {
            val response = api.getChatMessages(server, userId)
            if (response.isSuccessful) {
                val remote = response.body() ?: emptyList()
                val mineIds = chatDao.getMessages(server)
                    .filter { it.isMine && it.id > 0 }
                    .map { it.id }
                    .toSet()

                val syncedEntities = remote.map { dto ->
                    dto.toEntity(isSynced = true).copy(
                        isMine = dto.userId == userId || mineIds.contains(dto.id ?: 0L)
                    )
                }
                // Если на сервере появились сообщения — актуализируем синхронизированную часть,
                // сохраняя все локальные несинхронизированные сообщения.
                if (syncedEntities.isNotEmpty()) {
                    chatDao.replaceSyncedMessages(server, syncedEntities)
                }
                Result.Success(getCachedMessages(server))
            } else if (response.code() == 404) {
                Result.Success(getCachedMessages(server))
            } else {
                Result.Error("Ошибка загрузки чата: ${response.code()}", response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(e.toUserMessage())
        }
    }

    suspend fun sendMessage(
        server: String,
        userId: Long,
        senderNickname: String,
        text: String
    ): Result<Unit> {
        val tempId = nextLocalTempId()
        val local = ChatMessageEntity(
            id = tempId,
            server = server,
            userId = userId,
            senderNickname = senderNickname,
            text = text,
            timestamp = System.currentTimeMillis(),
            isMine = true,
            isSynced = false
        )
        chatDao.insert(local)
        eventLogger.log(userId, "chat_message_sent", server = server, payload = text)

        return try {
            val response = api.sendChatMessage(local.toDto())
            val remote = response.body()
            if (response.isSuccessful && remote != null) {
                chatDao.deleteById(tempId)
                chatDao.upsertAll(
                    listOf(remote.toEntity(isSynced = true).copy(isMine = true))
                )
                Result.Success(Unit)
            } else {
                Result.Error("Ошибка отправки сообщения: ${response.code()}", response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            // При офлайне сообщение остаётся в Room с иконкой ожидания (isSynced = false)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.toUserMessage())
        }
    }

    suspend fun getCachedMessages(server: String): List<ChatMessageDto> =
        chatDao.getMessages(server).map { it.toDto() }

    private suspend fun syncPendingMessages(server: String) {
        val pending = chatDao.getUnsynced(server)
        for (entity in pending) {
            try {
                val response = api.sendChatMessage(entity.toDto())
                val remote = response.body()
                if (response.isSuccessful && remote != null) {
                    chatDao.deleteById(entity.id)
                    chatDao.upsertAll(
                        listOf(remote.toEntity(isSynced = true).copy(isMine = true))
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                break
            }
        }
    }

    companion object {
        private val localIdCounter = AtomicLong(-System.currentTimeMillis())
        private fun nextLocalTempId(): Long = localIdCounter.decrementAndGet()
    }
}
