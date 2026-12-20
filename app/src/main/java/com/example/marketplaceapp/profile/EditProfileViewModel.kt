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
    val nickname: String = "",
    val phone: String = "",
    val vkLink: String = "",
    val discord: String = "",
    val selectedServers: Set<String> = emptySet(),
    val isFormInitialized: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val canEdit: Boolean = true,
    val daysUntilEdit: Int = 0,
    val user: UserDto? = null,
    val error: String? = null
) {
    val canSubmit: Boolean
        get() = canEdit && !isSaving && nickname.isNotBlank()
}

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
                    val user = result.data
                    val canEdit = userRepository.canUpdateProfile(userId)
                    val daysLeft = userRepository.daysUntilProfileUpdate(userId)
                    _uiState.update { state ->
                        if (state.isFormInitialized) {
                            state.copy(
                                user = user,
                                canEdit = canEdit,
                                daysUntilEdit = daysLeft,
                                isLoading = false
                            )
                        } else {
                            state.copy(
                                user = user,
                                nickname = user.nickname.orEmpty(),
                                phone = user.phone.orEmpty(),
                                vkLink = user.vkLink.orEmpty(),
                                discord = user.discord.orEmpty(),
                                selectedServers = parseServers(user.servers),
                                isFormInitialized = true,
                                canEdit = canEdit,
                                daysUntilEdit = daysLeft,
                                isLoading = false
                            )
                        }
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(error = result.message, isLoading = false) }
                }
            }
        }
    }

    private fun toggleServer(server: String) {
        _uiState.update { state ->
            if (!state.canEdit) return@update state
            val next = if (server in state.selectedServers) {
                state.selectedServers - server
            } else {
                state.selectedServers + server
            }
            state.copy(selectedServers = next)
        }
    }

    private fun submit(userId: Long) {
        val state = _uiState.value
        if (state.nickname.isBlank()) {
            _uiState.update { it.copy(error = "Никнейм не может быть пустым") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null, isSuccess = false) }

            // Передаём пустую строку "" явно (не null), чтобы пользователь мог очистить VK / Discord
            val request = UpdateUserRequest(
                nickname = state.nickname.trim(),
                phone = state.phone.trim(),
                vkLink = state.vkLink.trim(),
                discord = state.discord.trim(),
                servers = state.selectedServers.sorted().joinToString(",")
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

    private fun parseServers(raw: String): Set<String> =
        raw.split(',').map { it.trim() }.filter { it.isNotBlank() }.toSet()

    fun onEvent(event: EditProfileEvent) {
        when (event) {
            is EditProfileEvent.Load -> load(event.userId)
            is EditProfileEvent.NicknameChanged -> _uiState.update { it.copy(nickname = event.value, error = null) }
            is EditProfileEvent.PhoneChanged -> _uiState.update { it.copy(phone = event.value, error = null) }
            is EditProfileEvent.VkLinkChanged -> _uiState.update { it.copy(vkLink = event.value, error = null) }
            is EditProfileEvent.DiscordChanged -> _uiState.update { it.copy(discord = event.value, error = null) }
            is EditProfileEvent.ToggleServer -> toggleServer(event.server)
            is EditProfileEvent.Submit -> submit(event.userId)
            EditProfileEvent.ResetSuccess -> _uiState.update { it.copy(isSuccess = false) }
            EditProfileEvent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }
}

sealed interface EditProfileEvent {
    data class Load(val userId: Long) : EditProfileEvent
    data class NicknameChanged(val value: String) : EditProfileEvent
    data class PhoneChanged(val value: String) : EditProfileEvent
    data class VkLinkChanged(val value: String) : EditProfileEvent
    data class DiscordChanged(val value: String) : EditProfileEvent
    data class ToggleServer(val server: String) : EditProfileEvent
    data class Submit(val userId: Long) : EditProfileEvent
    data object ResetSuccess : EditProfileEvent
    data object ClearError : EditProfileEvent
}
