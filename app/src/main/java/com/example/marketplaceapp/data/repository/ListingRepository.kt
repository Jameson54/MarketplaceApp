package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.toUserMessage
import com.example.marketplaceapp.data.local.ListingDao
import com.example.marketplaceapp.data.local.ListingEntity
import com.example.marketplaceapp.data.local.toEntity
import com.example.marketplaceapp.data.model.CreateListingRequest
import com.example.marketplaceapp.data.model.ListingDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ListingRepository(
    private val api: ApiService,
    private val listingDao: ListingDao,
    private val eventLogger: AppEventLogger
) {

    fun observeUserListings(userId: Long): Flow<List<ListingDto>> =
        listingDao.observeUserListings(userId).map { list -> list.map { it.toDto() } }

    fun observeServerListings(server: String, category: String): Flow<List<ListingDto>> =
        listingDao.observeServerListings(server, category).map { list -> list.map { it.toDto() } }

    suspend fun refreshServerListings(server: String, category: String): Result<List<ListingDto>> = try {
        val response = api.getServerListings(server, category)
        if (response.isSuccessful) {
            val list = response.body() ?: emptyList()
            listingDao.upsertAll(list.map { it.toEntity() })
            Result.Success(list)
        } else {
            Result.Error("Ошибка загрузки: ${response.code()}", response.code())
        }
    } catch (e: Exception) {
        Result.Error(e.toUserMessage())
    }

    suspend fun getUserListings(userId: Long): List<ListingDto> =
        listingDao.getUserListings(userId).map { it.toDto() }

    suspend fun getServerListings(server: String, category: String): List<ListingDto> =
        listingDao.getServerListings(server, category).map { it.toDto() }

    suspend fun createListing(request: CreateListingRequest): Result<ListingDto> {
        val local = ListingEntity(
            userId = request.userId,
            title = request.title,
            description = request.description,
            price = request.price,
            priceDisplay = request.priceDisplay,
            category = request.category,
            listingServer = request.listingServer,
            mediaId = request.mediaId,
            mediaType = request.mediaType,
            createdAt = nowIso(),
            isSynced = false
        )
        val localId = listingDao.upsert(local)
        eventLogger.log(
            userId = request.userId,
            eventType = "listing_created",
            server = request.listingServer,
            category = request.category,
            payload = request.title
        )
        val localDto = local.copy(id = localId).toDto()

        return try {
            val response = api.createListing(request)
            val remote = response.body()
            if (response.isSuccessful && remote != null) {

                listingDao.deleteById(localId)
                listingDao.upsert(remote.toEntity(isSynced = true))
                Result.Success(remote)
            } else {
                Result.Success(localDto)
            }
        } catch (e: Exception) {

            Result.Success(localDto)
        }
    }

    suspend fun deleteListing(id: Long): Result<Unit> {
        val listing = listingDao.getById(id)
        listingDao.deleteById(id)
        eventLogger.log(
            userId = listing?.userId ?: 0L,
            eventType = "listing_deleted",
            server = listing?.listingServer,
            category = listing?.category
        )
        return try {
            val response = api.deleteListing(id)
            if (response.isSuccessful) Result.Success(Unit)
            else Result.Error("Ошибка удаления: ${response.code()}", response.code())
        } catch (e: Exception) {
            Result.Success(Unit)
        }
    }

    suspend fun uploadMedia(file: File, mediaType: String?): Result<String> = try {
        eventLogger.log(0L, "media_upload", payload = file.name)
        val mime = when (mediaType) {
            "photo" -> "image/jpeg"
            "video" -> "video/mp4"
            else -> "application/octet-stream"
        }
        val part = MultipartBody.Part.createFormData(
            "file", file.name, file.asRequestBody(mime.toMediaTypeOrNull())
        )
        val response = api.uploadMedia(part)
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.Success(body.url)
        } else {
            Result.Error("Ошибка загрузки медиа: ${response.code()}", response.code())
        }
    } catch (e: Exception) {
        Result.Error(e.toUserMessage())
    }

    private fun nowIso(): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date())
}
