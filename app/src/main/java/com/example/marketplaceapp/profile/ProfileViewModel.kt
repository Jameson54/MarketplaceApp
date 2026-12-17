package com.example.marketplaceapp.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.model.UserDto
import com.example.marketplaceapp.data.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val user: UserDto? = null,
    val myListingsCount: Int = 0,
    val error: String? = null,
    val isOffline: Boolean = false
)

class ProfileViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    private var userJob: Job? = null
    private var listingsJob: Job? = null

    fun loadProfile(userId: Long) {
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

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, isOffline = false) }
            val userResult = userRepository.refreshUser(userId)
            val listingsResult = userRepository.refreshUserListings(userId)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isOffline = userResult is Result.Error || listingsResult is Result.Error,
                    error = (userResult as? Result.Error)?.message
                )
            }
        }
    }

    fun uploadAvatar(userId: Long, file: File) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdating = true, error = null) }

            when (val result = userRepository.uploadAvatar(userId, file)) {
                is Result.Success -> {
                    _uiState.update { it.copy(user = result.data, isUpdating = false) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isUpdating = false, error = result.message) }
                }
                Result.Loading -> Unit
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.LoadProfile -> loadProfile(event.userId)
            is ProfileEvent.UploadAvatar -> uploadAvatar(event.userId, event.file)
            ProfileEvent.ClearError -> clearError()
        }
    }
}

sealed interface ProfileEvent {
    data class LoadProfile(val userId: Long) : ProfileEvent
    data class UploadAvatar(val userId: Long, val file: File) : ProfileEvent
    data object ClearError : ProfileEvent
}
