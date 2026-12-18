package com.example.marketplaceapp.data.api

import com.example.marketplaceapp.data.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterUserRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/change-password/{userId}")
    suspend fun changePassword(
        @Path("userId") userId: Long,
        @Body request: ChangePasswordRequest
    ): Response<AuthResponse>

    @GET("api/users/{userId}")
    suspend fun getUser(@Path("userId") userId: Long): Response<UserDto>

    @PUT("api/users/{userId}")
    suspend fun updateUser(
        @Path("userId") userId: Long,
        @Body request: UpdateUserRequest
    ): Response<UserDto>

    @Multipart
    @POST("api/users/{userId}/avatar")
    suspend fun uploadAvatar(
        @Path("userId") userId: Long,
        @Part file: MultipartBody.Part
    ): Response<UserDto>

    @Multipart
    @POST("api/media/upload")
    suspend fun uploadMedia(
        @Part file: MultipartBody.Part
    ): Response<MediaUploadResponse>

    @POST("api/listings")
    suspend fun createListing(@Body request: CreateListingRequest): Response<ListingDto>

    @GET("api/listings/user/{userId}")
    suspend fun getUserListings(@Path("userId") userId: Long): Response<List<ListingDto>>

    @GET("api/listings/server")
    suspend fun getServerListings(
        @Query("server") server: String,
        @Query("category") category: String
    ): Response<List<ListingDto>>

    @POST("api/listings/{id}/view")
    suspend fun recordListingView(
        @Path("id") id: Long,
        @Query("userId") userId: Long
    ): Response<Map<String, Long>>

    @DELETE("api/listings/{id}")
    suspend fun deleteListing(@Path("id") id: Long): Response<Void>

    @GET("api/chat/messages")
    suspend fun getChatMessages(
        @Query("server") server: String,
        @Query("userId") userId: Long? = null
    ): Response<List<ChatMessageDto>>

    @POST("api/chat/messages")
    suspend fun sendChatMessage(@Body request: ChatMessageDto): Response<ChatMessageDto>
}
