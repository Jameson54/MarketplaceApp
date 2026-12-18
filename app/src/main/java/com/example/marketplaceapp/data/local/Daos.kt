package com.example.marketplaceapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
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

    @Query("SELECT * FROM listings WHERE isSynced = 0 ORDER BY createdAt ASC")
    suspend fun getUnsynced(): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ListingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(listings: List<ListingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(listing: ListingEntity): Long

    @Query("DELETE FROM listings WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM listings WHERE userId = :userId AND isSynced = 1")
    suspend fun deleteSyncedUserListings(userId: Long)

    @Query("DELETE FROM listings WHERE listingServer = :server AND category = :category AND isSynced = 1")
    suspend fun deleteSyncedServerListings(server: String, category: String)

    @Query("UPDATE listings SET viewsCount = :viewsCount WHERE id = :id")
    suspend fun updateViewsCount(id: Long, viewsCount: Long)

    @Transaction
    suspend fun replaceSyncedUserListings(userId: Long, listings: List<ListingEntity>) {
        deleteSyncedUserListings(userId)
        if (listings.isNotEmpty()) {
            upsertAll(listings)
        }
    }

    @Transaction
    suspend fun replaceSyncedServerListings(
        server: String,
        category: String,
        listings: List<ListingEntity>
    ) {
        deleteSyncedServerListings(server, category)
        if (listings.isNotEmpty()) {
            upsertAll(listings)
        }
    }
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE server = :server ORDER BY timestamp ASC, id ASC")
    fun observeMessages(server: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE server = :server")
    suspend fun getMessages(server: String): List<ChatMessageEntity>

    @Query("SELECT * FROM chat_messages WHERE server = :server AND isSynced = 0 ORDER BY timestamp ASC")
    suspend fun getUnsynced(server: String): List<ChatMessageEntity>

    @Query("DELETE FROM chat_messages WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(messages: List<ChatMessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE server = :server AND isSynced = 1")
    suspend fun deleteSyncedForServer(server: String)

    @Transaction
    suspend fun replaceSyncedMessages(server: String, messages: List<ChatMessageEntity>) {
        deleteSyncedForServer(server)
        if (messages.isNotEmpty()) {
            upsertAll(messages)
        }
    }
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

@Dao
interface CacheMetaDao {
    @Query("SELECT updatedAt FROM cache_meta WHERE key = :key")
    suspend fun getUpdatedAt(key: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(meta: CacheMetaEntity)
}
