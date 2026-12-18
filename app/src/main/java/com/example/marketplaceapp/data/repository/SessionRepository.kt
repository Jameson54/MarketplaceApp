package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.data.SessionManager

/**
 * Репозиторий сессии пользователя — абстрагирует хранение текущей сессии в DataStore,
 * чтобы SessionViewModel обращался только к слою репозиториев.
 */
class SessionRepository(
    private val sessionManager: SessionManager
) {
    suspend fun saveUser(userId: Long, nickname: String, servers: String) =
        sessionManager.saveUser(userId, nickname, servers)

    suspend fun getUserId(): Long? = sessionManager.getUserId()

    suspend fun getNickname(): String? = sessionManager.getNickname()

    suspend fun getServers(): String? = sessionManager.getServers()

    suspend fun saveServers(servers: String) = sessionManager.saveServers(servers)

    suspend fun saveNickname(nickname: String) = sessionManager.saveNickname(nickname)

    suspend fun clear() = sessionManager.clear()
}
