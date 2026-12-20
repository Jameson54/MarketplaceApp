package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.local.CacheMetaDao
import com.example.marketplaceapp.data.local.CacheMetaEntity
import com.example.marketplaceapp.data.local.ListingDao
import com.example.marketplaceapp.data.local.ListingEntity
import com.example.marketplaceapp.data.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ListingRepositoryTest {

    @Test
    fun refreshRespectsTtlAndInvalidatesDeletedSyncedListings() = runTest {
        val dao = FakeListingDao()
        val metaDao = FakeCacheMetaDao()
        val api = FakeListingApiService()
        val repo = ListingRepository(api, dao, metaDao)

        api.serverListings = listOf(
            sampleDto(id = 1L, title = "Дом 1"),
            sampleDto(id = 2L, title = "Дом 2")
        )

        val first = repo.refreshServerListings("01", PropertyCategories.HOUSE, force = false)
        assertTrue(first is Result.Success)
        assertEquals(1, api.getServerListingsCalls)
        assertEquals(2, dao.getServerListings("01", PropertyCategories.HOUSE).size)

        // Повторный вызов в пределах TTL не должен обращаться к сети
        val cached = repo.refreshServerListings("01", PropertyCategories.HOUSE, force = false)
        assertTrue(cached is Result.Success)
        assertEquals(1, api.getServerListingsCalls)

        // При force = true и удалении объявления #2 на сервере оно должно исчезнуть из кэша
        api.serverListings = listOf(sampleDto(id = 1L, title = "Дом 1"))
        val forced = repo.refreshServerListings("01", PropertyCategories.HOUSE, force = true)
        assertTrue(forced is Result.Success)
        assertEquals(2, api.getServerListingsCalls)
        val remaining = dao.getServerListings("01", PropertyCategories.HOUSE)
        assertEquals(listOf(1L), remaining.map { it.id })
    }

    @Test
    fun offlineListingCreationGetsNegativeTempIdAndSyncsLater() = runTest {
        val dao = FakeListingDao()
        val metaDao = FakeCacheMetaDao()
        val api = FakeListingApiService().apply { failNetworkOnCreate = true }
        val repo = ListingRepository(api, dao, metaDao)

        val offlineResult = repo.createListing(sampleCreateRequest("Офлайн дом"))
        assertTrue(offlineResult is Result.Success)
        val stored = dao.getUnsynced()
        assertEquals(1, stored.size)
        assertTrue(stored.first().id < 0L)

        // Сеть вернулась — синхронизируем отложенную запись
        api.failNetworkOnCreate = false
        api.nextCreatedId = 77L
        repo.syncPendingListings()

        assertTrue(dao.getUnsynced().isEmpty())
        assertEquals(listOf(77L), dao.getUserListings(10L).map { it.id })
    }

    @Test
    fun offlineDeleteLeavesServerListingInRoomAndReturnsError() = runTest {
        val dao = FakeListingDao()
        val metaDao = FakeCacheMetaDao()
        val api = FakeListingApiService().apply { failNetworkOnDelete = true }
        val repo = ListingRepository(api, dao, metaDao)

        dao.upsert(sampleDto(id = 55L, title = "Серверный лот").let {
            ListingEntity(
                id = 55L, userId = 10L, title = it.title, description = it.description,
                price = it.price, priceDisplay = it.priceDisplay, category = it.category,
                listingServer = it.listingServer, isSynced = true
            )
        })

        val result = repo.deleteListing(55L)
        assertTrue(result is Result.Error)
        // Запись не удалена из Room, чтобы не «воскресать» после появления сети
        assertEquals(1, dao.getUserListings(10L).size)
    }

    @Test
    fun syncPendingRemoves4xxRejectedEntryInsteadOfLoopingForever() = runTest {
        val dao = FakeListingDao()
        val metaDao = FakeCacheMetaDao()
        val api = FakeListingApiService().apply { failNetworkOnCreate = true }
        val repo = ListingRepository(api, dao, metaDao)

        repo.createListing(sampleCreateRequest("Невалидный лот"))
        assertEquals(1, dao.getUnsynced().size)

        api.failNetworkOnCreate = false
        api.rejectCreateWith400 = true
        repo.syncPendingListings()

        assertTrue(dao.getUnsynced().isEmpty())
    }

    @Test(expected = CancellationException::class)
    fun cancellationExceptionIsRethrown() = runTest {
        val dao = FakeListingDao()
        val metaDao = FakeCacheMetaDao()
        val api = FakeListingApiService().apply { throwCancellationOnGetServer = true }
        val repo = ListingRepository(api, dao, metaDao)

        repo.refreshServerListings("01", PropertyCategories.HOUSE, force = true)
    }

    private fun sampleCreateRequest(title: String) = CreateListingRequest(
        userId = 10L,
        category = PropertyCategories.HOUSE,
        title = title,
        description = "Описание",
        price = 50_000.0,
        priceDisplay = "50.000 ₽",
        listingServer = "01",
        mediaId = null,
        mediaType = null,
        showContacts = ListingRepository.DEFAULT_SHOW_CONTACTS
    )

    private fun sampleDto(id: Long, title: String) = ListingDto(
        id = id,
        userId = 10L,
        sellerNickname = "Tester",
        title = title,
        description = "Desc",
        price = 100_000.0,
        priceDisplay = "100.000 ₽",
        category = PropertyCategories.HOUSE,
        listingServer = "01",
        mediaId = null,
        mediaType = null,
        createdAt = "2026-12-18T12:00:00",
        viewsCount = 0L
    )
}

internal class FakeCacheMetaDao : CacheMetaDao {
    private val map = mutableMapOf<String, Long>()
    override suspend fun getUpdatedAt(key: String): Long? = map[key]
    override suspend fun upsert(meta: CacheMetaEntity) {
        map[meta.key] = meta.updatedAt
    }
}

internal class FakeListingDao : ListingDao {
    private val items = MutableStateFlow<List<ListingEntity>>(emptyList())

    override fun observeUserListings(userId: Long): Flow<List<ListingEntity>> =
        items.map { list -> list.filter { it.userId == userId } }

    override fun observeServerListings(server: String, category: String): Flow<List<ListingEntity>> =
        items.map { list -> list.filter { it.listingServer == server && it.category == category } }

    override suspend fun getServerListings(server: String, category: String): List<ListingEntity> =
        items.value.filter { it.listingServer == server && it.category == category }

    override suspend fun getUserListings(userId: Long): List<ListingEntity> =
        items.value.filter { it.userId == userId }

    override suspend fun getUnsynced(): List<ListingEntity> =
        items.value.filter { !it.isSynced }

    override suspend fun getById(id: Long): ListingEntity? =
        items.value.firstOrNull { it.id == id }

    override suspend fun upsertAll(listings: List<ListingEntity>) {
        val byId = items.value.associateBy { it.id }.toMutableMap()
        listings.forEach { byId[it.id] = it }
        items.value = byId.values.toList()
    }

    override suspend fun upsert(listing: ListingEntity): Long {
        upsertAll(listOf(listing))
        return listing.id
    }

    override suspend fun deleteById(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }

    override suspend fun deleteSyncedUserListings(userId: Long) {
        items.value = items.value.filterNot { it.userId == userId && it.isSynced }
    }

    override suspend fun deleteSyncedServerListings(server: String, category: String) {
        items.value = items.value.filterNot {
            it.listingServer == server && it.category == category && it.isSynced
        }
    }

    override suspend fun updateViewsCount(id: Long, viewsCount: Long) {
        items.value = items.value.map { if (it.id == id) it.copy(viewsCount = viewsCount) else it }
    }
}

private class FakeListingApiService : ApiService {
    var serverListings: List<ListingDto> = emptyList()
    var getServerListingsCalls: Int = 0
    var failNetworkOnCreate: Boolean = false
    var rejectCreateWith400: Boolean = false
    var failNetworkOnDelete: Boolean = false
    var throwCancellationOnGetServer: Boolean = false
    var nextCreatedId: Long = 100L

    override suspend fun getServerListings(server: String, category: String): Response<List<ListingDto>> {
        if (throwCancellationOnGetServer) throw CancellationException("Cancelled")
        getServerListingsCalls++
        return Response.success(serverListings)
    }

    override suspend fun createListing(request: CreateListingRequest): Response<ListingDto> {
        if (failNetworkOnCreate) throw IOException("Offline")
        if (rejectCreateWith400) {
            return Response.error(400, """{"error":"Bad request"}""".toResponseBody("application/json".toMediaType()))
        }
        return Response.success(
            ListingDto(
                id = nextCreatedId++,
                userId = request.userId,
                sellerNickname = "Tester",
                title = request.title,
                description = request.description,
                price = request.price,
                priceDisplay = request.priceDisplay,
                category = request.category,
                listingServer = request.listingServer,
                mediaId = request.mediaId,
                mediaType = request.mediaType,
                createdAt = "2026-12-18T12:00:00",
                viewsCount = 0L
            )
        )
    }

    override suspend fun deleteListing(id: Long): Response<Void> {
        if (failNetworkOnDelete) throw IOException("Offline")
        return Response.success(null)
    }

    override suspend fun register(request: RegisterUserRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun login(request: LoginRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun changePassword(userId: Long, request: ChangePasswordRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun getUser(userId: Long): Response<UserDto> = error("not stubbed")
    override suspend fun updateUser(userId: Long, request: UpdateUserRequest): Response<UserDto> = error("not stubbed")
    override suspend fun uploadAvatar(userId: Long, file: MultipartBody.Part): Response<UserDto> = error("not stubbed")
    override suspend fun uploadMedia(file: MultipartBody.Part): Response<MediaUploadResponse> = error("not stubbed")
    override suspend fun getUserListings(userId: Long): Response<List<ListingDto>> = Response.success(emptyList())
    override suspend fun recordListingView(id: Long, userId: Long): Response<Map<String, Long>> =
        Response.success(mapOf("viewsCount" to 1L))
    override suspend fun getChatMessages(server: String, userId: Long?): Response<List<ChatMessageDto>> =
        Response.success(emptyList())
    override suspend fun sendChatMessage(request: ChatMessageDto): Response<ChatMessageDto> = error("not stubbed")
}
