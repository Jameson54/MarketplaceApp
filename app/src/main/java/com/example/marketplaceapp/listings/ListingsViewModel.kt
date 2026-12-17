package com.example.marketplaceapp.listings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.model.ListingDto
import com.example.marketplaceapp.data.model.PropertyCategories
import com.example.marketplaceapp.data.repository.ListingRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ListingsUiState(
    val isLoading: Boolean = true,
    val listings: List<ListingDto> = emptyList(),
    val selectedServer: String = "01",
    val selectedCategory: String = PropertyCategories.HOUSE,
    val error: String? = null,
    val isOffline: Boolean = false
)

class ListingsViewModel(
    private val listingRepository: ListingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListingsUiState())
    val uiState: StateFlow<ListingsUiState> = _uiState

    private var observeJob: Job? = null

    init {
        observeListings()
        refresh()
    }

    fun selectServer(server: String) {
        if (_uiState.value.selectedServer == server) return
        _uiState.update { it.copy(selectedServer = server, listings = emptyList()) }
        observeListings()
        refresh()
    }

    fun selectCategory(category: String) {
        if (_uiState.value.selectedCategory == category) return
        _uiState.update { it.copy(selectedCategory = category, listings = emptyList()) }
        observeListings()
        refresh()
    }

    fun observeListings() {
        observeJob?.cancel()
        val server = _uiState.value.selectedServer
        val category = _uiState.value.selectedCategory
        observeJob = viewModelScope.launch {
            listingRepository.observeServerListings(server, category).collect { items ->
                _uiState.update { it.copy(listings = items, isLoading = false) }
            }
        }
    }

    fun refresh() {
        val server = _uiState.value.selectedServer
        val category = _uiState.value.selectedCategory
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, isOffline = false) }
            when (val result = listingRepository.refreshServerListings(server, category)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(listings = result.data, isLoading = false, isOffline = false)
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, isOffline = true, error = result.message)
                    }
                }
                Result.Loading -> Unit
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onEvent(event: ListingsEvent) {
        when (event) {
            is ListingsEvent.SelectServer -> selectServer(event.server)
            is ListingsEvent.SelectCategory -> selectCategory(event.category)
            ListingsEvent.Refresh -> refresh()
            ListingsEvent.ObserveListings -> observeListings()
            ListingsEvent.ClearError -> clearError()
        }
    }
}

sealed interface ListingsEvent {
    data class SelectServer(val server: String) : ListingsEvent
    data class SelectCategory(val category: String) : ListingsEvent
    data object Refresh : ListingsEvent
    data object ObserveListings : ListingsEvent
    data object ClearError : ListingsEvent
}
