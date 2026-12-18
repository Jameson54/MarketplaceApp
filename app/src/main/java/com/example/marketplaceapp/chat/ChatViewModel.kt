package com.example.marketplaceapp.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.model.ChatMessageDto
import com.example.marketplaceapp.data.repository.ChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ChatUiState(
    val isLoading: Boolean = false,
    val messages: List<ChatMessageDto> = emptyList(),
    val selectedServer: String = "",
    val availableServers: List<String> = emptyList(),
    val error: String? = null,
    val isOffline: Boolean = false
)

class ChatViewModel(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var userId: Long = 0L
    private var nickname: String = ""
    private var observerJob: Job? = null
    private var refreshJob: Job? = null
    private var pollingJob: Job? = null

    private fun start(servers: String, userId: Long, nickname: String) {
        this.userId = userId
        this.nickname = nickname

        val parsed = parseServers(servers)
        val currentSelected = _uiState.value.selectedServer
        // Сохраняем текущий выбранный сервер при повороте экрана, если он остаётся в списке доступных
        val nextSelected = if (currentSelected in parsed) {
            currentSelected
        } else {
            parsed.firstOrNull().orEmpty()
        }
        val serverChanged = nextSelected != currentSelected

        _uiState.update {
            it.copy(
                availableServers = parsed,
                selectedServer = nextSelected,
                messages = if (serverChanged) emptyList() else it.messages,
                error = null,
                isOffline = false
            )
        }
        if (serverChanged || observerJob == null) {
            observeSelectedServer()
            refresh()
        }
        if (pollingJob == null || pollingJob?.isActive != true) {
            startPolling()
        }
    }

    private fun selectServer(server: String) {
        if (_uiState.value.selectedServer == server) return
        _uiState.update {
            it.copy(
                selectedServer = server,
                messages = emptyList(),
                isLoading = true,
                error = null,
                isOffline = false
            )
        }
        observeSelectedServer()
        refresh()
    }

    private fun sendMessage(text: String) {
        val server = _uiState.value.selectedServer
        val trimmed = text.trim()
        if (server.isBlank() || trimmed.isBlank()) return

        viewModelScope.launch {
            when (val result = chatRepository.sendMessage(server, userId, nickname, trimmed)) {
                is Result.Success -> refresh()
                is Result.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    private fun refresh() {
        val server = _uiState.value.selectedServer
        if (server.isBlank()) return

        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            when (val result = chatRepository.refreshMessages(server, userId)) {
                is Result.Success -> {
                    // Сообщения приходят реактивно из Room Flow (SSOT), включая офлайн-сообщения
                    if (_uiState.value.selectedServer == server) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = null,
                                isOffline = false
                            )
                        }
                    }
                }
                is Result.Error -> {
                    if (_uiState.value.selectedServer == server) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isOffline = true,
                                error = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    private fun observeSelectedServer() {
        observerJob?.cancel()
        val server = _uiState.value.selectedServer
        if (server.isBlank()) {
            _uiState.update { it.copy(isLoading = false) }
            return
        }

        observerJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            chatRepository.observeMessages(server).collect { messages ->
                if (_uiState.value.selectedServer == server) {
                    _uiState.update { it.copy(messages = messages, isLoading = false) }
                }
            }
        }
    }

    private fun startPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(POLL_INTERVAL_MS)
                refresh()
            }
        }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    override fun onCleared() {
        observerJob?.cancel()
        refreshJob?.cancel()
        pollingJob?.cancel()
        super.onCleared()
    }

    private fun parseServers(servers: String): List<String> =
        servers.split(SERVERS_SEPARATOR)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

    fun onEvent(event: ChatEvent) {
        when (event) {
            is ChatEvent.Start -> start(event.servers, event.userId, event.nickname)
            is ChatEvent.SelectServer -> selectServer(event.server)
            is ChatEvent.SendMessage -> sendMessage(event.text)
            ChatEvent.Refresh -> refresh()
            ChatEvent.ClearError -> clearError()
        }
    }

    companion object {
        private const val POLL_INTERVAL_MS = 5_000L
        private val SERVERS_SEPARATOR = Regex("[,;\\s]+")
    }
}

sealed interface ChatEvent {
    data class Start(val servers: String, val userId: Long, val nickname: String) : ChatEvent
    data class SelectServer(val server: String) : ChatEvent
    data class SendMessage(val text: String) : ChatEvent
    data object Refresh : ChatEvent
    data object ClearError : ChatEvent
}
