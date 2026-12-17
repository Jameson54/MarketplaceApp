package com.example.marketplaceapp.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.initializer
import coil.compose.AsyncImage
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.data.api.RetrofitClient
import com.example.marketplaceapp.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userId: Long,
    onEditClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onChatClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = run {
        val app = LocalContext.current.applicationContext as MarketplaceApplication
        viewModelFactory {
            initializer { ProfileViewModel(app.container.userRepository) }
        }
    })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val avatarLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val file = File(context.cacheDir, "avatar_${System.currentTimeMillis()}.jpg")
                try {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        file.outputStream().use { output -> input.copyTo(output) }
                    }
                    viewModel.onEvent(ProfileEvent.UploadAvatar(userId, file))
                } catch (e: Exception) {

                }
            }
        }
    }

    LaunchedEffect(userId) {
        viewModel.onEvent(ProfileEvent.LoadProfile(userId))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { FestiveHeader("Профиль", "🎄 Ваши данные") },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(ProfileEvent.LoadProfile(userId)) }) {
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

            val user = uiState.user
            when {
                uiState.isLoading && user == null -> {
                    LoadingBox()
                }
                user == null -> {
                    StatusMessage(
                        message = uiState.error ?: "Не удалось загрузить профиль",
                        isError = uiState.error != null,
                        onRetry = { viewModel.onEvent(ProfileEvent.LoadProfile(userId)) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clickable { avatarLauncher.launch("image/*") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (user.avatarUrl != null) {
                                        AsyncImage(
                                            model = "${RetrofitClient.BASE_URL}" +
                                                "${user.avatarUrl?.trimStart('/')}" +
                                                "?t=${System.currentTimeMillis()}",
                                            contentDescription = "Аватар",
                                            modifier = Modifier
                                                .size(96.dp)
                                                .clip(CircleShape)
                                                .border(3.dp, Color.White, CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Аватар",
                                            modifier = Modifier.size(64.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(28.dp)
                                            .background(MaterialTheme.colorScheme.secondary, CircleShape)
                                            .border(2.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("📷", fontSize = 12.sp)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "🎅 ${user.nickname ?: "Гость"}",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = "@${user.login}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (uiState.isUpdating) {
                                    Spacer(Modifier.height(8.dp))
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        if (uiState.isOffline) {
                            StatusMessage(
                                message = "Нет сети — показаны сохранённые данные",
                                onRetry = { viewModel.onEvent(ProfileEvent.LoadProfile(userId)) }
                            )
                        }

                        SectionCard(title = "Контакты") {
                            InfoRow("📱 Телефон", user.phone ?: "не указан")
                            InfoRow("🔗 ВКонтакте", user.vkLink ?: "не указан")
                            InfoRow("🎮 Discord", user.discord ?: "не указан")
                        }

                        SectionCard(title = "Игровая информация") {
                            InfoRow("🌍 Серверы", user.servers.ifBlank { "не выбраны" })
                            InfoRow("📋 Мои объявления", uiState.myListingsCount.toString())
                            InfoRow("👤 Логин", user.login)
                            InfoRow("🆔 ID пользователя", user.userId.toString())
                        }

                        OutlinedButton(
                            onClick = onEditClick,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("✏️ Редактировать профиль") }

                        OutlinedButton(
                            onClick = onChatClick,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("💬 Чат по серверам") }

                        OutlinedButton(
                            onClick = onSettingsClick,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("⚙️ Настройки") }

                        uiState.error?.let { error ->
                            StatusMessage(message = error, isError = true)
                        }

                        TextButton(
                            onClick = onLogout,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("🚪 Выйти", color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }
    }
}
