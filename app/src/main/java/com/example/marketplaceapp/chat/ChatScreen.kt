package com.example.marketplaceapp.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.data.model.ChatMessageDto
import com.example.marketplaceapp.ui.components.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    userId: Long,
    servers: String,
    nickname: String,
    onBack: () -> Unit,
    viewModel: ChatViewModel = viewModel(factory = run {
        val app = LocalContext.current.applicationContext as MarketplaceApplication
        viewModelFactory {
            initializer { ChatViewModel(app.container.chatRepository) }
        }
    })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    var messageText by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(userId, servers, nickname) {
        viewModel.onEvent(ChatEvent.Start(servers, userId, nickname))
    }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    FestiveHeader(
                        title = "Чат",
                        subtitle = "🎄 Сервер ${uiState.selectedServer.ifBlank { "—" }}"
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("← Назад") }
                },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(ChatEvent.Refresh) }) {
                        Text("🔄")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SnowfallBackground(Modifier.matchParentSize())

            if (uiState.availableServers.isEmpty()) {
                EmptyState(
                    message = "В профиле не указаны серверы — чат недоступен",
                    emoji = "🎄",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(
                            items = uiState.availableServers,
                            key = { it }
                        ) { server ->
                            ServerChip(
                                server = server,
                                selected = server == uiState.selectedServer,
                                onClick = { viewModel.onEvent(ChatEvent.SelectServer(server)) }
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when {
                            uiState.isLoading && uiState.messages.isEmpty() -> {
                                LoadingBox()
                            }
                            uiState.messages.isEmpty() -> {
                                EmptyState(
                                    message = "На сервере ${uiState.selectedServer} пока нет сообщений.\nНапишите первым! 🎁",
                                    emoji = "💬"
                                )
                            }
                            else -> {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(
                                        items = uiState.messages,
                                        key = { msg -> msg.id ?: "${msg.timestamp}_${msg.userId}_${msg.text.hashCode()}" }
                                    ) { message ->
                                        MessageBubble(message = message)
                                    }
                                }
                            }
                        }

                        uiState.error?.let { error ->
                            StatusMessage(
                                message = if (uiState.isOffline) {
                                    "Нет сети — показаны сохранённые сообщения"
                                } else {
                                    error
                                },
                                isError = !uiState.isOffline,
                                onRetry = { viewModel.onEvent(ChatEvent.Refresh) },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            label = { Text("Сообщение") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                        )
                        Button(
                            onClick = {
                                if (messageText.isNotBlank()) {
                                    viewModel.onEvent(ChatEvent.SendMessage(messageText))
                                    messageText = ""
                                }
                            },
                            enabled = messageText.isNotBlank() && uiState.selectedServer.isNotBlank()
                        ) { Text("➤") }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessageDto) {
    val alignment = if (message.isMine) Alignment.CenterEnd else Alignment.CenterStart
    val containerColor = if (message.isMine) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentSize(align = alignment)
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = containerColor)) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.senderNickname.ifBlank { "Неизвестно" },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = formatTime(message.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!message.isSynced) {
                        Text("⏳", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private fun formatTime(timestamp: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
