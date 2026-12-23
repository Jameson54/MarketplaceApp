package com.example.marketplaceapp.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.repository.SessionRepository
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
    private val sessionRepository: SessionRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionUiState())
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private var profileJob: Job? = null

    init {
        observeSessionExpiry()
        restoreSession()
    }

    private fun observeSessionExpiry() {
        viewModelScope.launch {
            userRepository.sessionExpired.collect {
                logout()
            }
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            val savedId = sessionRepository.getUserId()
            if (savedId == null || savedId <= 0) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    userId = savedId,
                    nickname = sessionRepository.getNickname().orEmpty(),
                    servers = sessionRepository.getServers().orEmpty()
                )
            }
            observeProfile(savedId)
            // Проверяем, что пользователь из сохранённой сессии ещё существует на сервере.
            // Если сервер вернёт 404, UserRepository.sessionExpired сбросит сессию (см. observeSessionExpiry).
            // При отсутствии сети ошибка не содержит кода 404, поэтому офлайн-вход продолжает работать.
            userRepository.refreshUser(savedId, force = true)
        }
    }

    private fun login(userId: Long, nickname: String, servers: String) {
        viewModelScope.launch {
            sessionRepository.saveUser(userId, nickname, servers)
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

                if (nickname != sessionRepository.getNickname()) {
                    sessionRepository.saveNickname(nickname)
                }
                if (servers != sessionRepository.getServers()) {
                    sessionRepository.saveServers(servers)
                }
            }
        }
    }

    private fun logout() {
        profileJob?.cancel()
        profileJob = null
        viewModelScope.launch {
            sessionRepository.clear()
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
