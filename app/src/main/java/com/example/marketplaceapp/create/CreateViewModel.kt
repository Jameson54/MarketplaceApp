package com.example.marketplaceapp.create

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.model.CreateListingRequest
import com.example.marketplaceapp.data.repository.ListingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

class CreateViewModel(
    private val listingRepository: ListingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateUiState())
    val uiState: StateFlow<CreateUiState> = _uiState.asStateFlow()

    private fun createListing(
        userId: Long,
        title: String,
        description: String,
        price: Double,
        priceDisplay: String,
        category: String,
        server: String,
        mediaUri: Uri?,
        mediaType: String?
    ) {
        if (title.isBlank() || description.isBlank() || price <= 0.0) {
            _uiState.update { it.copy(error = "Заполните все поля и укажите цену") }
            return
        }

        viewModelScope.launch {
            _uiState.value = CreateUiState(isLoading = true)

            var mediaId: String? = null
            if (mediaUri != null) {
                when (val uploaded = listingRepository.uploadMedia(mediaUri, mediaType)) {
                    is Result.Success -> mediaId = uploaded.data
                    is Result.Error -> {
                        _uiState.value = CreateUiState(error = uploaded.message)
                        return@launch
                    }
                }
            }

            val request = CreateListingRequest(
                userId = userId,
                category = category,
                title = title.trim(),
                description = description.trim(),
                price = price,
                priceDisplay = priceDisplay,
                listingServer = server,
                mediaId = mediaId,
                mediaType = mediaType,
                showContacts = DEFAULT_SHOW_CONTACTS
            )

            when (val result = listingRepository.createListing(request)) {
                is Result.Success -> {
                    _uiState.value = CreateUiState(isSuccess = true)
                }
                is Result.Error -> {
                    _uiState.value = CreateUiState(error = result.message)
                }
            }
        }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun resetState() {
        _uiState.value = CreateUiState()
    }

    fun onEvent(event: CreateEvent) {
        when (event) {
            is CreateEvent.CreateListing -> createListing(
                userId = event.userId,
                title = event.title,
                description = event.description,
                price = event.price,
                priceDisplay = event.priceDisplay,
                category = event.category,
                server = event.server,
                mediaUri = event.mediaUri,
                mediaType = event.mediaType
            )
            CreateEvent.ClearError -> clearError()
            CreateEvent.ResetState -> resetState()
        }
    }

    companion object {
        const val DEFAULT_SHOW_CONTACTS = "tg,vk"
    }
}

sealed interface CreateEvent {
    data class CreateListing(
        val userId: Long,
        val title: String,
        val description: String,
        val price: Double,
        val priceDisplay: String,
        val category: String,
        val server: String,
        val mediaUri: Uri?,
        val mediaType: String?
    ) : CreateEvent
    data object ClearError : CreateEvent
    data object ResetState : CreateEvent
}
