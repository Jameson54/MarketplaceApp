package com.example.marketplaceapp.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_session")

class SessionManager(private val context: Context) {

    companion object {
        val USER_ID = longPreferencesKey("user_id")
        val NICKNAME = stringPreferencesKey("nickname")
        val SERVERS = stringPreferencesKey("servers")
        val IS_REGISTERED = stringPreferencesKey("is_registered")
    }

    suspend fun saveUser(userId: Long, nickname: String, servers: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_ID] = userId
            prefs[NICKNAME] = nickname
            prefs[SERVERS] = servers
            prefs[IS_REGISTERED] = "true"
        }
    }

    suspend fun getUserId(): Long? {
        return context.dataStore.data.map { it[USER_ID] }.first()
    }

    suspend fun getNickname(): String? {
        return context.dataStore.data.map { it[NICKNAME] }.first()
    }

    suspend fun getServers(): String? {
        return context.dataStore.data.map { it[SERVERS] }.first()
    }

    suspend fun saveServers(servers: String) {
        context.dataStore.edit { it[SERVERS] = servers }
    }

    suspend fun saveNickname(nickname: String) {
        context.dataStore.edit { it[NICKNAME] = nickname }
    }

    suspend fun isRegistered(): Boolean {
        return context.dataStore.data.map { it[IS_REGISTERED] == "true" }.first()
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
