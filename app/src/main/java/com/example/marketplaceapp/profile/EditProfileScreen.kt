package com.example.marketplaceapp.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.ui.components.FestiveHeader
import com.example.marketplaceapp.ui.components.SectionCard
import com.example.marketplaceapp.ui.components.ServerChip
import com.example.marketplaceapp.ui.components.SnowfallBackground
import com.example.marketplaceapp.ui.components.StatusMessage
import com.example.marketplaceapp.util.GameServers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    userId: Long,
    onSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: EditProfileViewModel = viewModel(factory = run {
        val app = LocalContext.current.applicationContext as MarketplaceApplication
        viewModelFactory {
            initializer { EditProfileViewModel(app.container.userRepository) }
        }
    })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var isFormInitialized by rememberSaveable { mutableStateOf(false) }
    var nickname by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var vkLink by rememberSaveable { mutableStateOf("") }
    var discord by rememberSaveable { mutableStateOf("") }
    var serversText by rememberSaveable { mutableStateOf("") }

    val selectedServers = remember(serversText) {
        serversText.split(',')
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toSet()
    }

    fun toggleServer(server: String) {
        val next = if (server in selectedServers) selectedServers - server else selectedServers + server
        serversText = next.sorted().joinToString(",")
    }

    LaunchedEffect(userId) {
        viewModel.onEvent(EditProfileEvent.Load(userId))
    }

    // Инициализируем поля формы только один раз, чтобы поворот экрана не затирал несохранённый ввод
    LaunchedEffect(uiState.user) {
        val user = uiState.user
        if (!isFormInitialized && user != null) {
            nickname = user.nickname.orEmpty()
            phone = user.phone.orEmpty()
            vkLink = user.vkLink.orEmpty()
            discord = user.discord.orEmpty()
            serversText = user.servers
            isFormInitialized = true
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.onEvent(EditProfileEvent.ResetSuccess)
            onSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { FestiveHeader("Редактировать профиль", "✏️ Измените нужные поля") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("← Назад") }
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

            when {
                uiState.isLoading && uiState.user == null -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!uiState.canEdit && uiState.daysUntilEdit > 0) {
                            StatusMessage(
                                message = "Профиль можно редактировать раз в 14 дней. Осталось ${uiState.daysUntilEdit} дн.",
                                isError = true
                            )
                        }

                        SectionCard(title = "Основное") {
                            OutlinedTextField(
                                value = nickname,
                                onValueChange = { nickname = it },
                                label = { Text("Никнейм") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = uiState.canEdit
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Телефон в игре") },
                                placeholder = { Text("555-1234") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = uiState.canEdit
                            )
                        }

                        SectionCard(title = "Контакты") {
                            Text(
                                text = "Пустое поле — оставить как есть",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Start
                            )
                            Spacer(Modifier.height(4.dp))
                            OutlinedTextField(
                                value = vkLink,
                                onValueChange = { vkLink = it },
                                label = { Text("ВКонтакте") },
                                placeholder = { Text("https://vk.com/...") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = uiState.canEdit
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = discord,
                                onValueChange = { discord = it },
                                label = { Text("Discord") },
                                placeholder = { Text("username#1234") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = uiState.canEdit
                            )
                        }

                        SectionCard(title = "Серверы") {
                            GameServers.ALL.chunked(3).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    row.forEach { server ->
                                        ServerChip(
                                            server = server,
                                            selected = server in selectedServers,
                                            onClick = { if (uiState.canEdit) toggleServer(server) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        uiState.error?.let { error ->
                            StatusMessage(message = error, isError = true)
                        }

                        Button(
                            onClick = {
                                viewModel.onEvent(
                                    EditProfileEvent.UpdateProfile(
                                        userId = userId,
                                        nickname = nickname,
                                        phone = phone,
                                        vkLink = vkLink.ifBlank { null },
                                        discord = discord.ifBlank { null },
                                        servers = selectedServers.sorted().joinToString(",")
                                    )
                                )
                            },
                            enabled = uiState.canEdit && !uiState.isSaving && nickname.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (uiState.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("💾 Сохранить")
                            }
                        }

                        TextButton(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("← Назад") }
                    }
                }
            }
        }
    }
}
