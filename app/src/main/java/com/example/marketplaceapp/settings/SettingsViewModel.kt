package com.example.marketplaceapp.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isLoading: Boolean = false,
    val lastPasswordChange: Long? = null,
    val hasPassword: Boolean = false,
    val canChangePassword: Boolean = false,
    val daysLeft: Int = 0,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val effects: SharedFlow<String> = _effects.asSharedFlow()

    private fun sendEffect(message: String) {
        _effects.tryEmit(message)
    }

    private fun load(userId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val lastChange = settingsRepository.getLastPasswordChange(userId)
            val hasPassword = settingsRepository.hasPassword(userId)
            val canChange = settingsRepository.canChangePassword(userId)
            val daysLeft = settingsRepository.daysUntilPasswordChange(userId)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    lastPasswordChange = lastChange,
                    hasPassword = hasPassword,
                    canChangePassword = canChange,
                    daysLeft = daysLeft
                )
            }
            if (!canChange && daysLeft > 0) {
                sendEffect("Следующая смена через $daysLeft дн.")
            }
        }
    }

    private fun changePassword(userId: Long, oldPassword: String, newPassword: String) {
        if (newPassword.length < MIN_PASSWORD_LENGTH) {
            val message = "Пароль минимум $MIN_PASSWORD_LENGTH символов"
            _uiState.update { it.copy(error = message) }
            sendEffect(message)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, isSuccess = false) }

            when (val result = settingsRepository.changePassword(userId, newPassword, oldPassword)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            lastPasswordChange = System.currentTimeMillis(),
                            hasPassword = true,
                            canChangePassword = false,
                            daysLeft = PASSWORD_COOLDOWN_DAYS,
                            isSuccess = true
                        )
                    }
                    sendEffect("Пароль успешно изменён")
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                    sendEffect(result.message)
                }
            }
        }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun resetSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.Load -> load(event.userId)
            is SettingsEvent.ChangePassword -> changePassword(
                event.userId, event.oldPassword, event.newPassword
            )
            SettingsEvent.ClearError -> clearError()
            SettingsEvent.ResetSuccess -> resetSuccess()
        }
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 6
        const val PASSWORD_COOLDOWN_DAYS = 14
    }
}

sealed interface SettingsEvent {
    data class Load(val userId: Long) : SettingsEvent
    data class ChangePassword(
        val userId: Long,
        val oldPassword: String,
        val newPassword: String
    ) : SettingsEvent
    data object ClearError : SettingsEvent
    data object ResetSuccess : SettingsEvent
}
