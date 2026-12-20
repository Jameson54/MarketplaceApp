package com.example.marketplaceapp.create

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.model.CreateListingRequest
import com.example.marketplaceapp.data.model.PropertyCategories
import com.example.marketplaceapp.data.repository.ListingRepository
import com.example.marketplaceapp.util.GameServers
import com.example.marketplaceapp.util.PriceFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateUiState(
    val title: String = "",
    val description: String = "",
    val priceText: String = "",
    val selectedCategory: String = PropertyCategories.HOUSE,
    val selectedServer: String = GameServers.DEFAULT,
    val mediaUri: Uri? = null,
    val mediaType: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
) {
    val price: Double
        get() = runCatching { PriceFormatter.parse(priceText) }.getOrDefault(0.0)

    val canSubmit: Boolean
        get() = !isLoading && title.isNotBlank() && description.isNotBlank() && price > 0.0
}

class CreateViewModel(
    private val listingRepository: ListingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateUiState())
    val uiState: StateFlow<CreateUiState> = _uiState.asStateFlow()

    private fun onMediaPicked(uri: Uri) {
        val detectedType = listingRepository.detectMediaType(uri)
        if (detectedType == null) {
            _uiState.update { it.copy(error = "Поддерживаются только фото и видео") }
            return
        }
        _uiState.update { it.copy(mediaUri = uri, mediaType = detectedType, error = null) }
    }

    private fun submit(userId: Long) {
        val state = _uiState.value
        val parsedPrice = state.price
        if (state.title.isBlank() || state.description.isBlank() || parsedPrice <= 0.0) {
            _uiState.update { it.copy(error = "Заполните все поля и укажите цену больше нуля") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            var mediaId: String? = null
            if (state.mediaUri != null) {
                when (val uploaded = listingRepository.uploadMedia(state.mediaUri, state.mediaType)) {
                    is Result.Success -> mediaId = uploaded.data
                    is Result.Error -> {
                        _uiState.update { it.copy(isLoading = false, error = uploaded.message) }
                        return@launch
                    }
                }
            }

            val request = CreateListingRequest(
                userId = userId,
                category = state.selectedCategory,
                title = state.title.trim(),
                description = state.description.trim(),
                price = parsedPrice,
                priceDisplay = PriceFormatter.display(state.priceText),
                listingServer = state.selectedServer,
                mediaId = mediaId,
                mediaType = state.mediaType,
                showContacts = ListingRepository.DEFAULT_SHOW_CONTACTS
            )

            when (val result = listingRepository.createListing(request)) {
                is Result.Success -> {
                    _uiState.value = CreateUiState(isSuccess = true)
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    fun onEvent(event: CreateEvent) {
        when (event) {
            is CreateEvent.TitleChanged -> _uiState.update { it.copy(title = event.value, error = null) }
            is CreateEvent.DescriptionChanged -> _uiState.update { it.copy(description = event.value, error = null) }
            is CreateEvent.PriceChanged -> _uiState.update {
                it.copy(priceText = PriceFormatter.format(event.value), error = null)
            }
            is CreateEvent.CategorySelected -> _uiState.update { it.copy(selectedCategory = event.category) }
            is CreateEvent.ServerSelected -> _uiState.update { it.copy(selectedServer = event.server) }
            is CreateEvent.MediaPicked -> onMediaPicked(event.uri)
            CreateEvent.MediaCleared -> _uiState.update { it.copy(mediaUri = null, mediaType = null) }
            is CreateEvent.Submit -> submit(event.userId)
            CreateEvent.ClearError -> _uiState.update { it.copy(error = null) }
            CreateEvent.ResetState -> _uiState.value = CreateUiState()
        }
    }
}

sealed interface CreateEvent {
    data class TitleChanged(val value: String) : CreateEvent
    data class DescriptionChanged(val value: String) : CreateEvent
    data class PriceChanged(val value: String) : CreateEvent
    data class CategorySelected(val category: String) : CreateEvent
    data class ServerSelected(val server: String) : CreateEvent
    data class MediaPicked(val uri: Uri) : CreateEvent
    data object MediaCleared : CreateEvent
    data class Submit(val userId: Long) : CreateEvent
    data object ClearError : CreateEvent
    data object ResetState : CreateEvent
}
