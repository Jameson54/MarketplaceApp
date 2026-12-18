package com.example.marketplaceapp.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.model.ListingDto
import com.example.marketplaceapp.data.model.UserDto
import com.example.marketplaceapp.data.repository.ListingRepository
import com.example.marketplaceapp.data.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var observingUserId: Long? = null
    private var userJob: Job? = null
    private var listingsJob: Job? = null
    private var refreshJob: Job? = null

    private fun load(userId: Long, force: Boolean) {
        if (observingUserId != userId) {
            observingUserId = userId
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
        }

        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, isOffline = false) }
            listingRepository.syncPendingListings()

            val (userResult, listingsResult) = coroutineScope {
                val userDeferred = async { userRepository.refreshUser(userId, force = force) }
                val listingsDeferred = async { userRepository.refreshUserListings(userId, force = force) }
                userDeferred.await() to listingsDeferred.await()
            }

            val message = (userResult as? Result.Error)?.message
                ?: (listingsResult as? Result.Error)?.message

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isOffline = userResult is Result.Error || listingsResult is Result.Error,
                    error = message
                )
            }
        }
    }

    private fun deleteListing(id: Long, userId: Long) {
        viewModelScope.launch {
            when (val result = listingRepository.deleteListing(id)) {
                is Result.Success -> {
                    userRepository.refreshUserListings(userId, force = true)
                }
                is Result.Error -> {
                    _uiState.update { it.copy(error = result.message) }
                }
            }
        }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.Load -> load(event.userId, force = event.force)
            is HomeEvent.DeleteListing -> deleteListing(event.id, event.userId)
            HomeEvent.ClearError -> clearError()
        }
    }
}

sealed interface HomeEvent {
    data class Load(val userId: Long, val force: Boolean = false) : HomeEvent
    data class DeleteListing(val id: Long, val userId: Long) : HomeEvent
    data object ClearError : HomeEvent
}
