package com.example.marketplaceapp.data.repository

import android.net.Uri
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.local.CacheMetaDao
import com.example.marketplaceapp.data.local.CacheMetaEntity
import com.example.marketplaceapp.data.local.ListingDao
import com.example.marketplaceapp.data.local.ListingEntity
import com.example.marketplaceapp.data.local.toEntity
import com.example.marketplaceapp.data.model.CreateListingRequest
import com.example.marketplaceapp.data.model.ListingDto
import com.example.marketplaceapp.data.parseServerErrorMessage
import com.example.marketplaceapp.data.toUserMessage
import com.example.marketplaceapp.util.DateUtils
import com.example.marketplaceapp.util.MediaFileHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

class ListingRepository(
    private val api: ApiService,
    private val listingDao: ListingDao,
    private val cacheMetaDao: CacheMetaDao,
    private val eventLogger: AppEventLogger,
    private val mediaFileHelper: MediaFileHelper? = null
) {

    fun observeUserListings(userId: Long): Flow<List<ListingDto>> =
        listingDao.observeUserListings(userId).map { list -> list.map { it.toDto() } }

    fun observeServerListings(server: String, category: String): Flow<List<ListingDto>> =
        listingDao.observeServerListings(server, category).map { list -> list.map { it.toDto() } }

    /**
     * Стратегия "сначала кэш, потом сеть" + TTL-инвалидация и доотправка офлайн-объявлений.
     */
    suspend fun refreshServerListings(
        server: String,
        category: String,
        force: Boolean = false
    ): Result<List<ListingDto>> {
        val metaKey = serverCacheKey(server, category)
        val cached = listingDao.getServerListings(server, category)
        if (!force && cached.isNotEmpty() && isCacheFresh(metaKey)) {
            return Result.Success(cached.map { it.toDto() })
        }

        // Перед загрузкой свежих данных пробуем синхронизировать локально созданные объявления
        syncPendingListings()

        return try {
            val response = api.getServerListings(server, category)
            if (response.isSuccessful) {
                val list = response.body() ?: emptyList()
                listingDao.replaceSyncedServerListings(
                    server = server,
                    category = category,
                    listings = list.map { it.toEntity(isSynced = true) }
                )
                cacheMetaDao.upsert(CacheMetaEntity(metaKey, System.currentTimeMillis()))
                Result.Success(list)
            } else {
                val message = parseServerErrorMessage(
                    response.errorBody()?.string(),
                    "Ошибка загрузки: ${response.code()}"
                )
                Result.Error(message, response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(e.toUserMessage())
        }
    }

    suspend fun getUserListings(userId: Long): List<ListingDto> =
        listingDao.getUserListings(userId).map { it.toDto() }

    suspend fun getServerListings(server: String, category: String): List<ListingDto> =
        listingDao.getServerListings(server, category).map { it.toDto() }

    suspend fun createListing(request: CreateListingRequest): Result<ListingDto> {
        val tempId = nextLocalTempId()
        val local = ListingEntity(
            id = tempId,
            userId = request.userId,
            title = request.title,
            description = request.description,
            price = request.price,
            priceDisplay = request.priceDisplay,
            category = request.category,
            listingServer = request.listingServer,
            mediaId = request.mediaId,
            mediaType = request.mediaType,
            createdAt = DateUtils.nowIso(),
            isSynced = false
        )
        listingDao.upsert(local)
        eventLogger.log(
            userId = request.userId,
            eventType = "listing_created",
            server = request.listingServer,
            category = request.category,
            payload = request.title
        )
        val localDto = local.toDto()

        return try {
            val response = api.createListing(request)
            val remote = response.body()
            if (response.isSuccessful && remote != null) {
                listingDao.deleteById(tempId)
                listingDao.upsert(remote.toEntity(isSynced = true))
                Result.Success(remote)
            } else {
                listingDao.deleteById(tempId)
                val message = parseServerErrorMessage(
                    response.errorBody()?.string(),
                    "Ошибка публикации: ${response.code()}"
                )
                Result.Error(message, response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            // При отсутствии сети оставляем запись в Room с isSynced = false для будущей синхронизации
            Result.Success(localDto)
        } catch (e: Exception) {
            listingDao.deleteById(tempId)
            Result.Error(e.toUserMessage("Не удалось создать объявление"))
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
        // Локальные несинхронизированные записи имеют отрицательный id — на сервере их ещё нет
        if (id < 0L) return Result.Success(Unit)

        return try {
            val response = api.deleteListing(id)
            if (response.isSuccessful) Result.Success(Unit)
            else Result.Error("Ошибка удаления: ${response.code()}", response.code())
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.toUserMessage())
        }
    }

    suspend fun recordView(listingId: Long, userId: Long) {
        if (listingId <= 0L || userId <= 0L) return
        try {
            val response = api.recordListingView(listingId, userId)
            val newCount = response.body()?.get("viewsCount")
            if (response.isSuccessful && newCount != null) {
                listingDao.updateViewsCount(listingId, newCount)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Просмотр — вспомогательная метрика, не ломаем UI при офлайне
        }
    }

    suspend fun uploadMedia(uri: Uri, mediaType: String?): Result<String> {
        val helper = mediaFileHelper ?: return Result.Error("Не удалось подготовить файл")
        val resolvedType = mediaType ?: helper.detectMediaType(uri)
        val file = helper.copyUriToCache(uri, prefix = "upload", mediaType = resolvedType)
            ?: return Result.Error("Не удалось прочитать выбранный файл")
        return try {
            uploadMedia(file, resolvedType)
        } finally {
            file.delete()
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
            val message = parseServerErrorMessage(
                response.errorBody()?.string(),
                "Ошибка загрузки медиа: ${response.code()}"
            )
            Result.Error(message, response.code())
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error(e.toUserMessage())
    }

    suspend fun syncPendingListings() {
        val pending = listingDao.getUnsynced()
        for (entity in pending) {
            val userId = entity.userId ?: continue
            val request = CreateListingRequest(
                userId = userId,
                category = entity.category.orEmpty(),
                title = entity.title.orEmpty(),
                description = entity.description.orEmpty(),
                price = entity.price ?: 0.0,
                priceDisplay = entity.priceDisplay.orEmpty(),
                listingServer = entity.listingServer.orEmpty(),
                mediaId = entity.mediaId,
                mediaType = entity.mediaType,
                showContacts = DEFAULT_SHOW_CONTACTS
            )
            try {
                val response = api.createListing(request)
                val remote = response.body()
                if (response.isSuccessful && remote != null) {
                    listingDao.deleteById(entity.id)
                    listingDao.upsert(remote.toEntity(isSynced = true))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Остановимся, если сеть всё ещё недоступна
                break
            }
        }
    }

    private suspend fun isCacheFresh(key: String): Boolean {
        val updatedAt = cacheMetaDao.getUpdatedAt(key) ?: return false
        return System.currentTimeMillis() - updatedAt < CACHE_TTL_MS
    }

    companion object {
        private const val DEFAULT_SHOW_CONTACTS = "tg,vk"
        private val CACHE_TTL_MS = TimeUnit.MINUTES.toMillis(2)
        private val localIdCounter = AtomicLong(-System.currentTimeMillis())

        private fun nextLocalTempId(): Long = localIdCounter.decrementAndGet()
        private fun serverCacheKey(server: String, category: String) = "listings_${server}_$category"
    }
}
