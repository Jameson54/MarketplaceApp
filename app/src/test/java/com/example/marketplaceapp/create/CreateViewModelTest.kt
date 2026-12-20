package com.example.marketplaceapp.create

import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.model.*
import com.example.marketplaceapp.data.repository.FakeCacheMetaDao
import com.example.marketplaceapp.data.repository.FakeListingDao
import com.example.marketplaceapp.data.repository.ListingRepository
import okhttp3.MultipartBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class CreateViewModelTest {

    @Test
    fun formEventsUpdateUiStateAndCanSubmit() {
        val repo = ListingRepository(NoOpCreateApi(), FakeListingDao(), FakeCacheMetaDao())
        val viewModel = CreateViewModel(repo)

        assertFalse(viewModel.uiState.value.canSubmit)

        viewModel.onEvent(CreateEvent.TitleChanged("Дом на Рублёвке"))
        viewModel.onEvent(CreateEvent.DescriptionChanged("Большой гараж"))
        viewModel.onEvent(CreateEvent.PriceChanged("1500000"))
        viewModel.onEvent(CreateEvent.CategorySelected(PropertyCategories.BUSINESS))
        viewModel.onEvent(CreateEvent.ServerSelected("07"))

        val state = viewModel.uiState.value
        assertEquals("Дом на Рублёвке", state.title)
        assertEquals("1.500.000", state.priceText)
        assertEquals(PropertyCategories.BUSINESS, state.selectedCategory)
        assertEquals("07", state.selectedServer)
        assertTrue(state.canSubmit)
    }
}

private class NoOpCreateApi : ApiService {
    override suspend fun register(request: RegisterUserRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun login(request: LoginRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun changePassword(userId: Long, request: ChangePasswordRequest): Response<AuthResponse> = error("not stubbed")
    override suspend fun getUser(userId: Long): Response<UserDto> = error("not stubbed")
    override suspend fun updateUser(userId: Long, request: UpdateUserRequest): Response<UserDto> = error("not stubbed")
    override suspend fun uploadAvatar(userId: Long, file: MultipartBody.Part): Response<UserDto> = error("not stubbed")
    override suspend fun uploadMedia(file: MultipartBody.Part): Response<MediaUploadResponse> = error("not stubbed")
    override suspend fun createListing(request: CreateListingRequest): Response<ListingDto> = error("not stubbed")
    override suspend fun getUserListings(userId: Long): Response<List<ListingDto>> = error("not stubbed")
    override suspend fun getServerListings(server: String, category: String): Response<List<ListingDto>> = error("not stubbed")
    override suspend fun recordListingView(id: Long, userId: Long): Response<Map<String, Long>> = error("not stubbed")
    override suspend fun deleteListing(id: Long): Response<Void> = error("not stubbed")
    override suspend fun getChatMessages(server: String, userId: Long?): Response<List<ChatMessageDto>> = error("not stubbed")
    override suspend fun sendChatMessage(request: ChatMessageDto): Response<ChatMessageDto> = error("not stubbed")
}
