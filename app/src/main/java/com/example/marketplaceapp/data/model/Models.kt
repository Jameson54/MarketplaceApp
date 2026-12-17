package com.example.marketplaceapp.data.model

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("userId") val userId: Long?,
    @SerializedName("login") val login: String,
    @SerializedName("nickname") val nickname: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("vkLink") val vkLink: String?,
    @SerializedName("discord") val discord: String?,
    @SerializedName("servers") val servers: String,
    @SerializedName("registrationDate") val registrationDate: String,
    @SerializedName("avatarUrl") val avatarUrl: String? = null,
    @SerializedName("lastProfileUpdate") val lastProfileUpdate: String? = null,
    @SerializedName("lastPasswordChange") val lastPasswordChange: String? = null,
    @SerializedName("passwordChangedAt") val passwordChangedAt: Long? = null
)

data class RegisterUserRequest(
    @SerializedName("login") val login: String,
    @SerializedName("password") val password: String,
    @SerializedName("nickname") val nickname: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("vkLink") val vkLink: String?,
    @SerializedName("discord") val discord: String?,
    @SerializedName("servers") val servers: String
)

data class ListingDto(
    @SerializedName("id") val id: Long?,
    @SerializedName("userId") val userId: Long?,
    @SerializedName("sellerNickname") val sellerNickname: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("price") val price: Double?,
    @SerializedName("priceDisplay") val priceDisplay: String?,
    @SerializedName("category") val category: String?,
    @SerializedName("listingServer") val listingServer: String?,
    @SerializedName("mediaId") val mediaId: String?,
    @SerializedName("mediaType") val mediaType: String?,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("viewsCount") val viewsCount: Long
)

data class CreateListingRequest(
    @SerializedName("userId") val userId: Long,
    @SerializedName("category") val category: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("price") val price: Double,
    @SerializedName("priceDisplay") val priceDisplay: String,
    @SerializedName("listingServer") val listingServer: String,
    @SerializedName("mediaId") val mediaId: String?,
    @SerializedName("mediaType") val mediaType: String?,
    @SerializedName("showContacts") val showContacts: String
)

data class UpdateUserRequest(
    @SerializedName("nickname") val nickname: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("vkLink") val vkLink: String?,
    @SerializedName("discord") val discord: String?,
    @SerializedName("servers") val servers: String?
)

data class LoginRequest(
    @SerializedName("login") val login: String,
    @SerializedName("password") val password: String
)

data class AuthResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("user") val user: UserDto?
)

data class MediaUploadResponse(
    @SerializedName("url") val url: String,
    @SerializedName("type") val type: String
)

data class ChatMessageDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("server") val server: String,
    @SerializedName("userId") val userId: Long,
    @SerializedName("senderNickname") val senderNickname: String,
    @SerializedName("text") val text: String,
    @SerializedName("timestamp") val timestamp: Long = System.currentTimeMillis(),
    @SerializedName("isMine") val isMine: Boolean = false,
    @SerializedName("isSynced") val isSynced: Boolean = true
)

data class ChangePasswordRequest(
    @SerializedName("oldPassword") val oldPassword: String,
    @SerializedName("newPassword") val newPassword: String
)
