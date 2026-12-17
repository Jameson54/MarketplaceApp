package com.example.marketplaceapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE userId = :userId")
    fun observeUser(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getUser(userId: Long): UserEntity?

    @Query("SELECT * FROM users WHERE login = :login LIMIT 1")
    suspend fun getUserByLogin(login: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("UPDATE users SET passwordHash = :hash, passwordChangedAt = :changedAt, isSynced = :isSynced WHERE userId = :userId")
    suspend fun updatePassword(userId: Long, hash: String, changedAt: Long, isSynced: Boolean)

    @Query("SELECT passwordHash FROM users WHERE userId = :userId")
    suspend fun getPasswordHash(userId: Long): String?

    @Query("SELECT passwordHash FROM users WHERE login = :login LIMIT 1")
    suspend fun getPasswordHashByLogin(login: String): String?
}

@Dao
interface ListingDao {
    @Query("SELECT * FROM listings WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserListings(userId: Long): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE listingServer = :server AND category = :category ORDER BY createdAt DESC")
    fun observeServerListings(server: String, category: String): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE listingServer = :server AND category = :category ORDER BY createdAt DESC")
    suspend fun getServerListings(server: String, category: String): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getUserListings(userId: Long): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ListingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(listings: List<ListingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(listing: ListingEntity): Long

    @Query("DELETE FROM listings WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM listings WHERE listingServer = :server")
    suspend fun clearServer(server: String)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE server = :server ORDER BY timestamp ASC, id ASC")
    fun observeMessages(server: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE server = :server")
    suspend fun getMessages(server: String): List<ChatMessageEntity>

    @Query("DELETE FROM chat_messages WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(messages: List<ChatMessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity): Long

    @Query("UPDATE chat_messages SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: Long)

    @Query("DELETE FROM chat_messages WHERE server = :server")
    suspend fun clearServer(server: String)
}

@Dao
interface EventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: AppEventEntity)

    @Query("SELECT * FROM app_events WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeEvents(userId: Long): Flow<List<AppEventEntity>>

    @Query("SELECT * FROM app_events ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 100): List<AppEventEntity>
}

@Dao
interface SettingsDao {
    @Query("SELECT value FROM app_settings WHERE key = :key")
    suspend fun getValue(key: String): String?

    @Query("SELECT value FROM app_settings WHERE key = :key")
    fun observeValue(key: String): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setValue(setting: AppSettingEntity)
}
