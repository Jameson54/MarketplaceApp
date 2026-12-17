package com.example.marketplaceapp.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.model.ListingDto
import com.example.marketplaceapp.data.model.UserDto
import com.example.marketplaceapp.data.repository.ListingRepository
import com.example.marketplaceapp.data.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val user: UserDto? = null,
    val listings: List<ListingDto> = emptyList(),
    val error: String? = null,
    val isOffline: Boolean = false
)

class HomeViewModel(
    private val userRepository: UserRepository,
    private val listingRepository: ListingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    private var userJob: Job? = null
    private var listingsJob: Job? = null

    fun load(userId: Long) {
        userJob?.cancel()
        listingsJob?.cancel()

        userJob = viewModelScope.launch {
            userRepository.observeUser(userId).collect { user ->
                _uiState.update { it.copy(user = user) }
            }
        }
        listingsJob = viewModelScope.launch {
            userRepository.observeUserListings(userId).collect { items ->
                _uiState.update { it.copy(listings = items, isLoading = false) }
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, isOffline = false) }
            val userResult = userRepository.refreshUser(userId)
            val listingsResult = userRepository.refreshUserListings(userId)

            var message: String? = null
            if (userResult is Result.Error) message = userResult.message
            if (message == null && listingsResult is Result.Error) message = listingsResult.message

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isOffline = userResult is Result.Error || listingsResult is Result.Error,
                    error = message
                )
            }
        }
    }

    fun deleteListing(id: Long, userId: Long) {
        viewModelScope.launch {
            when (val result = listingRepository.deleteListing(id)) {
                is Result.Success -> {
                    userRepository.refreshUserListings(userId)
                }
                is Result.Error -> {
                    _uiState.update { it.copy(error = result.message) }
                }
                Result.Loading -> Unit
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.Load -> load(event.userId)
            is HomeEvent.DeleteListing -> deleteListing(event.id, event.userId)
            HomeEvent.ClearError -> clearError()
        }
    }
}

sealed interface HomeEvent {
    data class Load(val userId: Long) : HomeEvent
    data class DeleteListing(val id: Long, val userId: Long) : HomeEvent
    data object ClearError : HomeEvent
}
