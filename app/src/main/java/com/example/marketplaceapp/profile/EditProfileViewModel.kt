package com.example.marketplaceapp.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.model.UpdateUserRequest
import com.example.marketplaceapp.data.model.UserDto
import com.example.marketplaceapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val canEdit: Boolean = true,
    val daysUntilEdit: Int = 0,
    val user: UserDto? = null,
    val error: String? = null
)

class EditProfileViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    private fun load(userId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = userRepository.getUser(userId)) {
                is Result.Success -> {
                    val canEdit = userRepository.canUpdateProfile(userId)
                    val daysLeft = userRepository.daysUntilProfileUpdate(userId)
                    _uiState.update {
                        it.copy(
                            user = result.data,
                            canEdit = canEdit,
                            daysUntilEdit = daysLeft,
                            isLoading = false
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(error = result.message, isLoading = false) }
                }
            }
        }
    }

    private fun updateProfile(
        userId: Long,
        nickname: String,
        phone: String,
        vkLink: String?,
        discord: String?,
        servers: String
    ) {
        if (nickname.isBlank()) {
            _uiState.update { it.copy(error = "Никнейм не может быть пустым") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null, isSuccess = false) }

            val request = UpdateUserRequest(
                nickname = nickname.trim(),
                phone = phone.trim(),
                vkLink = vkLink?.takeIf { it.isNotBlank() },
                discord = discord?.takeIf { it.isNotBlank() },
                servers = servers
            )

            when (val result = userRepository.updateUser(userId, request)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            user = result.data,
                            canEdit = false,
                            daysUntilEdit = UserRepository.PROFILE_COOLDOWN_DAYS.toInt(),
                            isSaving = false,
                            isSuccess = true
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isSaving = false, error = result.message) }
                }
            }
        }
    }

    private fun resetSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onEvent(event: EditProfileEvent) {
        when (event) {
            is EditProfileEvent.Load -> load(event.userId)
            is EditProfileEvent.UpdateProfile -> updateProfile(
                userId = event.userId,
                nickname = event.nickname,
                phone = event.phone,
                vkLink = event.vkLink,
                discord = event.discord,
                servers = event.servers
            )
            EditProfileEvent.ResetSuccess -> resetSuccess()
            EditProfileEvent.ClearError -> clearError()
        }
    }
}

sealed interface EditProfileEvent {
    data class Load(val userId: Long) : EditProfileEvent
    data class UpdateProfile(
        val userId: Long,
        val nickname: String,
        val phone: String,
        val vkLink: String?,
        val discord: String?,
        val servers: String
    ) : EditProfileEvent
    data object ResetSuccess : EditProfileEvent
    data object ClearError : EditProfileEvent
}
