package com.example.marketplaceapp.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.marketplaceapp.data.model.ChatMessageDto
import com.example.marketplaceapp.data.model.ListingDto
import com.example.marketplaceapp.data.model.UserDto
import com.example.marketplaceapp.util.DateUtils

@Entity(tableName = "users", indices = [Index(value = ["login"], unique = true)])
data class UserEntity(
    @PrimaryKey val userId: Long,
    val login: String,
    val nickname: String?,
    val phone: String?,
    val vkLink: String?,
    val discord: String?,
    val avatarUrl: String? = null,
    val servers: String = "",
    val registrationDate: String = "",
    val passwordHash: String? = null,
    val passwordChangedAt: Long? = null,
    val lastProfileUpdate: Long? = null,
    val isSynced: Boolean = true
) {
    fun toDto(): UserDto = UserDto(
        userId = userId,
        login = login,
        nickname = nickname,
        phone = phone,
        vkLink = vkLink,
        discord = discord,
        servers = servers,
        registrationDate = registrationDate,
        avatarUrl = avatarUrl,
        lastProfileUpdate = lastProfileUpdate?.toString(),
        lastPasswordChange = passwordChangedAt?.toString(),
        passwordChangedAt = passwordChangedAt
    )
}

fun UserDto.toEntity(
    passwordHash: String? = null,
    passwordChangedAt: Long? = this.passwordChangedAt ?: DateUtils.parseServerTimestamp(lastPasswordChange),
    lastProfileUpdateMillis: Long? = DateUtils.parseServerTimestamp(lastProfileUpdate),
    isSynced: Boolean = true
): UserEntity = UserEntity(
    userId = userId ?: 0L,
    login = login,
    nickname = nickname,
    phone = phone,
    vkLink = vkLink,
    discord = discord,
    avatarUrl = avatarUrl,
    servers = servers,
    registrationDate = registrationDate,
    passwordHash = passwordHash,
    passwordChangedAt = passwordChangedAt,
    lastProfileUpdate = lastProfileUpdateMillis,
    isSynced = isSynced
)

@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey val id: Long,
    val userId: Long? = null,
    val sellerNickname: String? = null,
    val title: String? = null,
    val description: String? = null,
    val price: Double? = null,
    val priceDisplay: String? = null,
    val category: String? = null,
    val listingServer: String? = null,
    val mediaId: String? = null,
    val mediaType: String? = null,
    val createdAt: String = "",
    val viewsCount: Long = 0,
    val isSynced: Boolean = true
) {
    fun toDto(): ListingDto = ListingDto(
        id = id.takeIf { it != 0L },
        userId = userId,
        sellerNickname = sellerNickname,
        title = title,
        description = description,
        price = price,
        priceDisplay = priceDisplay,
        category = category,
        listingServer = listingServer,
        mediaId = mediaId,
        mediaType = mediaType,
        createdAt = createdAt,
        viewsCount = viewsCount
    )
}

fun ListingDto.toEntity(isSynced: Boolean = true): ListingEntity = ListingEntity(
    id = id ?: -System.currentTimeMillis(),
    userId = userId,
    sellerNickname = sellerNickname,
    title = title,
    description = description,
    price = price,
    priceDisplay = priceDisplay,
    category = category,
    listingServer = listingServer,
    mediaId = mediaId,
    mediaType = mediaType,
    createdAt = createdAt,
    viewsCount = viewsCount,
    isSynced = isSynced
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: Long,
    val server: String,
    val userId: Long,
    val senderNickname: String,
    val text: String,
    val timestamp: Long,
    val isMine: Boolean = false,
    val isSynced: Boolean = true
) {
    fun toDto(): ChatMessageDto = ChatMessageDto(
        id = id.takeIf { it != 0L },
        server = server,
        userId = userId,
        senderNickname = senderNickname,
        text = text,
        timestamp = timestamp,
        isMine = isMine,
        isSynced = isSynced
    )
}

fun ChatMessageDto.toEntity(isSynced: Boolean = true): ChatMessageEntity = ChatMessageEntity(
    id = id ?: -System.currentTimeMillis(),
    server = server,
    userId = userId,
    senderNickname = senderNickname,
    text = text,
    timestamp = timestamp,
    isMine = isMine,
    isSynced = isSynced
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Entity(tableName = "app_events")
data class AppEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val eventType: String,
    val server: String? = null,
    val category: String? = null,
    val payload: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cache_meta")
data class CacheMetaEntity(
    @PrimaryKey val key: String,
    val updatedAt: Long
)
