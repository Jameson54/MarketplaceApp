package com.example.marketplaceapp.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.model.UserDto
import com.example.marketplaceapp.data.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val user: UserDto? = null,
    val myListingsCount: Int = 0,
    val avatarVersion: Long = 0L,
    val error: String? = null,
    val isOffline: Boolean = false
)

class ProfileViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var observingUserId: Long? = null
    private var userJob: Job? = null
    private var listingsJob: Job? = null
    private var refreshJob: Job? = null

    private fun loadProfile(userId: Long, force: Boolean) {
        if (observingUserId != userId) {
            observingUserId = userId
            userJob?.cancel()
            listingsJob?.cancel()

            userJob = viewModelScope.launch {
                userRepository.observeUser(userId).collect { user ->
                    _uiState.update { it.copy(user = user, isLoading = false) }
                }
            }
            listingsJob = viewModelScope.launch {
                userRepository.observeUserListings(userId).collect { listings ->
                    _uiState.update { it.copy(myListingsCount = listings.size) }
                }
            }
        }

        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, isOffline = false) }
            val (userResult, listingsResult) = coroutineScope {
                val userDeferred = async { userRepository.refreshUser(userId, force = force) }
                val listingsDeferred = async { userRepository.refreshUserListings(userId, force = force) }
                userDeferred.await() to listingsDeferred.await()
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isOffline = userResult is Result.Error || listingsResult is Result.Error,
                    error = (userResult as? Result.Error)?.message
                )
            }
        }
    }

    private fun uploadAvatar(userId: Long, uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdating = true, error = null) }

            when (val result = userRepository.uploadAvatar(userId, uri)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            user = result.data,
                            avatarVersion = System.currentTimeMillis(),
                            isUpdating = false
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isUpdating = false, error = result.message) }
                }
            }
        }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.LoadProfile -> loadProfile(event.userId, force = event.force)
            is ProfileEvent.UploadAvatar -> uploadAvatar(event.userId, event.uri)
            ProfileEvent.ClearError -> clearError()
        }
    }
}

sealed interface ProfileEvent {
    data class LoadProfile(val userId: Long, val force: Boolean = false) : ProfileEvent
    data class UploadAvatar(val userId: Long, val uri: Uri) : ProfileEvent
    data object ClearError : ProfileEvent
}
