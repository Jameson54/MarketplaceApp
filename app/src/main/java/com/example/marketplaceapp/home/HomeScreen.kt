package com.example.marketplaceapp.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.initializer
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.components.ListingCard
import com.example.marketplaceapp.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userId: Long,
    viewModel: HomeViewModel = viewModel(factory = run {
        val app = LocalContext.current.applicationContext as MarketplaceApplication
        viewModelFactory {
            initializer {
                HomeViewModel(app.container.userRepository, app.container.listingRepository)
            }
        }
    })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var listingToDelete by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(userId) {
        viewModel.onEvent(HomeEvent.Load(userId))
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(message = error)
        }
    }

    if (listingToDelete != null) {
        AlertDialog(
            onDismissRequest = { listingToDelete = null },
            title = { Text("Удалить объявление?") },
            text = { Text("Это действие нельзя отменить.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        listingToDelete?.let { viewModel.onEvent(HomeEvent.DeleteListing(it, userId)) }
                        listingToDelete = null
                    }
                ) {
                    Text("🗑 Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { listingToDelete = null }) { Text("Отмена") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { FestiveHeader("Главная", "🎄 Ваш профиль и объявления") },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(HomeEvent.Load(userId)) }) {
                        Text("🔄")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SnowfallBackground(Modifier.matchParentSize())

            when {
                uiState.isLoading && uiState.user == null && uiState.listings.isEmpty() -> {
                    LoadingBox()
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        uiState.user?.let { user ->
                            SectionCard(title = "Профиль") {
                                InfoRow("👤 Ник", user.nickname ?: "Гость")
                                InfoRow("📱 Телефон", user.phone ?: "не указан")
                                InfoRow("🌍 Серверы", user.servers.ifBlank { "не выбраны" })
                            }
                        }

                        if (uiState.isOffline) {
                            StatusMessage(
                                message = "Нет сети — показаны сохранённые данные",
                                onRetry = { viewModel.onEvent(HomeEvent.Load(userId)) }
                            )
                        }

                        SectionCard(title = "Мои объявления (${uiState.listings.size})") {
                            if (uiState.listings.isEmpty()) {
                                EmptyState(message = "У вас пока нет объявлений", emoji = "📭")
                            } else {
                                uiState.listings.forEach { listing ->
                                    ListingCard(
                                        listing = listing,
                                        showSeller = false,
                                        showDeleteButton = true,
                                        onDelete = { listingToDelete = it }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
