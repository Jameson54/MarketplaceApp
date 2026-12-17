package com.example.marketplaceapp.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.SessionManager
import com.example.marketplaceapp.data.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionUiState(
    val isLoading: Boolean = true,
    val userId: Long? = null,
    val nickname: String = "",
    val servers: String = "",
    val error: String? = null
) {
    val isLoggedIn: Boolean get() = userId != null
}

class SessionViewModel(
    private val sessionManager: SessionManager,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionUiState())
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private var profileJob: Job? = null

    init {
        restoreSession()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            val savedId = sessionManager.getUserId()
            if (savedId == null || savedId <= 0) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    userId = savedId,
                    nickname = sessionManager.getNickname().orEmpty(),
                    servers = sessionManager.getServers().orEmpty()
                )
            }
            observeProfile(savedId)
        }
    }

    private fun login(userId: Long, nickname: String, servers: String) {
        viewModelScope.launch {
            sessionManager.saveUser(userId, nickname, servers)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    userId = userId,
                    nickname = nickname,
                    servers = servers,
                    error = null
                )
            }
            observeProfile(userId)
        }
    }

    private fun observeProfile(userId: Long) {
        profileJob?.cancel()
        profileJob = viewModelScope.launch {
            userRepository.observeUser(userId).collect { user ->
                if (user == null) return@collect
                val nickname = user.nickname?.takeIf { it.isNotBlank() }
                    ?: _uiState.value.nickname
                val servers = user.servers.takeIf { it.isNotBlank() }
                    ?: _uiState.value.servers
                _uiState.update { it.copy(nickname = nickname, servers = servers) }

                if (nickname != sessionManager.getNickname()) {
                    sessionManager.saveNickname(nickname)
                }
                if (servers != sessionManager.getServers()) {
                    sessionManager.saveServers(servers)
                }
            }
        }
    }

    private fun logout() {
        profileJob?.cancel()
        profileJob = null
        viewModelScope.launch {
            sessionManager.clear()
            _uiState.value = SessionUiState(isLoading = false)
        }
    }

    fun onEvent(event: SessionEvent) {
        when (event) {
            is SessionEvent.LoginSuccess -> login(
                event.userId, event.nickname, event.servers
            )
            SessionEvent.Logout -> logout()
        }
    }
}

sealed interface SessionEvent {
    data class LoginSuccess(
        val userId: Long,
        val nickname: String,
        val servers: String
    ) : SessionEvent

    data object Logout : SessionEvent
}
