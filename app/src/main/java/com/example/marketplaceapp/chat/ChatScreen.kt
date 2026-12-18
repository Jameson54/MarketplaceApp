package com.example.marketplaceapp.chat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.data.model.ChatMessageDto
import com.example.marketplaceapp.ui.components.*
import com.example.marketplaceapp.ui.icons.AppIcons
import com.example.marketplaceapp.ui.theme.*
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
        containerColor = ObsidianBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        ScreenTopBarTitle(
                            title = "Чат сервера",
                            subtitle = if (uiState.selectedServer.isBlank()) "Нет серверов"
                            else "Канал #${uiState.selectedServer}"
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = AppIcons.ArrowBack,
                                contentDescription = "Назад",
                                modifier = Modifier.size(22.dp),
                                tint = TextPrimary
                            )
                        }
                    },
                    actions = {
                        if (uiState.selectedServer.isNotBlank()) {
                            LiveStatusPill(
                                text = if (uiState.isOffline) "ОФЛАЙН" else "LIVE",
                                isOnline = !uiState.isOffline
                            )
                        }
                        IconButton(onClick = { viewModel.onEvent(ChatEvent.Refresh) }) {
                            Icon(
                                imageVector = AppIcons.Refresh,
                                contentDescription = "Обновить",
                                modifier = Modifier.size(20.dp),
                                tint = BrandGold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CarbonSurface)
                )
                HorizontalDivider(color = CarbonBorder)
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            StreetCanvasBackground(
                modifier = Modifier.matchParentSize(),
                accentGlow = OnlineGreen
            )

            if (uiState.availableServers.isEmpty()) {
                EmptyState(
                    message = "В профиле не указаны серверы — чат недоступен",
                    icon = AppIcons.Chat,
                    accentColor = AccentViolet,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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

                    HorizontalDivider(color = CarbonBorderSubtle)

                    Box(modifier = Modifier.weight(1f)) {
                        when {
                            uiState.isLoading && uiState.messages.isEmpty() -> {
                                LoadingBox()
                            }
                            uiState.messages.isEmpty() -> {
                                EmptyState(
                                    message = "На сервере ${uiState.selectedServer} пока тихо.\nНапишите первое сообщение!",
                                    icon = AppIcons.Chat,
                                    accentColor = OnlineGreen
                                )
                            }
                            else -> {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(12.dp),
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
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(12.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = CarbonBorder)

                    Surface(color = CarbonSurface) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = messageText,
                                onValueChange = { messageText = it },
                                placeholder = { Text("Сообщение на сервер...") },
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                            )
                            FilledIconButton(
                                onClick = {
                                    if (messageText.isNotBlank()) {
                                        viewModel.onEvent(ChatEvent.SendMessage(messageText))
                                        messageText = ""
                                    }
                                },
                                enabled = messageText.isNotBlank() && uiState.selectedServer.isNotBlank(),
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = BrandGold,
                                    contentColor = TextOnGold,
                                    disabledContainerColor = CarbonElevated,
                                    disabledContentColor = TextSecondary
                                ),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.Send,
                                    contentDescription = "Отправить",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessageDto) {
    val alignment = if (message.isMine) Alignment.CenterEnd else Alignment.CenterStart
    val containerColor = if (message.isMine) BrandGoldTint else CarbonSurface
    val borderColor = if (message.isMine) BrandGold.copy(alpha = 0.45f) else CarbonBorder
    val bubbleShape = if (message.isMine) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentSize(align = alignment)
    ) {
        Surface(
            shape = bubbleShape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.widthIn(max = 295.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.senderNickname.ifBlank { "Неизвестно" },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (message.isMine) BrandGoldBright else AccentCyan
                    )
                    Text(
                        text = formatTime(message.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    if (!message.isSynced) {
                        Icon(
                            imageVector = AppIcons.Clock,
                            contentDescription = "Ожидает отправки",
                            modifier = Modifier.size(12.dp),
                            tint = BrandGold
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }
        }
    }
}

private fun formatTime(timestamp: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
