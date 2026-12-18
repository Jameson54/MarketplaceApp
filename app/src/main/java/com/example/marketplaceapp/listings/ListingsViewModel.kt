package com.example.marketplaceapp.listings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.model.ListingDto
import com.example.marketplaceapp.data.model.PropertyCategories
import com.example.marketplaceapp.data.repository.ListingRepository
import com.example.marketplaceapp.util.GameServers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ListingsUiState(
    val isLoading: Boolean = true,
    val listings: List<ListingDto> = emptyList(),
    val selectedServer: String = GameServers.DEFAULT,
    val selectedCategory: String = PropertyCategories.HOUSE,
    val error: String? = null,
    val isOffline: Boolean = false
)

class ListingsViewModel(
    private val listingRepository: ListingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListingsUiState())
    val uiState: StateFlow<ListingsUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null
    private var refreshJob: Job? = null

    init {
        observeListings()
        refresh(force = false)
    }

    private fun selectServer(server: String) {
        if (_uiState.value.selectedServer == server) return
        _uiState.update { it.copy(selectedServer = server, listings = emptyList()) }
        observeListings()
        refresh(force = false)
    }

    private fun selectCategory(category: String) {
        if (_uiState.value.selectedCategory == category) return
        _uiState.update { it.copy(selectedCategory = category, listings = emptyList()) }
        observeListings()
        refresh(force = false)
    }

    private fun observeListings() {
        observeJob?.cancel()
        val server = _uiState.value.selectedServer
        val category = _uiState.value.selectedCategory
        observeJob = viewModelScope.launch {
            listingRepository.observeServerListings(server, category).collect { items ->
                _uiState.update { it.copy(listings = items, isLoading = false) }
            }
        }
    }

    private fun refresh(force: Boolean) {
        refreshJob?.cancel()
        val server = _uiState.value.selectedServer
        val category = _uiState.value.selectedCategory
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, isOffline = false) }
            when (val result = listingRepository.refreshServerListings(server, category, force = force)) {
                is Result.Success -> {
                    // Список приходит реактивно из Room Flow (SSOT), здесь обновляем только флаги состояния
                    _uiState.update { it.copy(isLoading = false, isOffline = false, error = null) }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, isOffline = true, error = result.message)
                    }
                }
            }
        }
    }

    private fun recordView(listingId: Long, userId: Long) {
        viewModelScope.launch {
            listingRepository.recordView(listingId, userId)
        }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onEvent(event: ListingsEvent) {
        when (event) {
            is ListingsEvent.SelectServer -> selectServer(event.server)
            is ListingsEvent.SelectCategory -> selectCategory(event.category)
            is ListingsEvent.Refresh -> refresh(force = event.force)
            is ListingsEvent.RecordView -> recordView(event.listingId, event.userId)
            ListingsEvent.ClearError -> clearError()
        }
    }
}

sealed interface ListingsEvent {
    data class SelectServer(val server: String) : ListingsEvent
    data class SelectCategory(val category: String) : ListingsEvent
    data class Refresh(val force: Boolean = true) : ListingsEvent
    data class RecordView(val listingId: Long, val userId: Long) : ListingsEvent
    data object ClearError : ListingsEvent
}
