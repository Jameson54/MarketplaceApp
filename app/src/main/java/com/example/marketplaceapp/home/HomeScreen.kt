package com.example.marketplaceapp.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.ui.components.*
import com.example.marketplaceapp.ui.icons.AppIcons
import com.example.marketplaceapp.ui.theme.*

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
        viewModel.onEvent(HomeEvent.Load(userId, force = false))
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(message = error)
            viewModel.onEvent(HomeEvent.ClearError)
        }
    }

    if (listingToDelete != null) {
        AlertDialog(
            onDismissRequest = { listingToDelete = null },
            containerColor = CarbonSurface,
            title = { Text("Удалить объявление?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Это действие нельзя отменить.", color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        listingToDelete?.let { viewModel.onEvent(HomeEvent.DeleteListing(it, userId)) }
                        listingToDelete = null
                    }
                ) {
                    Text("УДАЛИТЬ", color = StreetCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { listingToDelete = null }) { Text("Отмена", color = TextSecondary) }
            }
        )
    }

    val serversCount = remember(uiState.user?.servers) {
        uiState.user?.servers?.split(',')?.count { it.isNotBlank() } ?: 0
    }
    val totalViews = remember(uiState.listings) {
        uiState.listings.sumOf { it.viewsCount }
    }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            Column {
                TopAppBar(
                    title = { MarketBrandCrest(compact = true) },
                    actions = {
                        LiveStatusPill(
                            text = if (uiState.isOffline) "ОФЛАЙН" else "В СЕТИ",
                            isOnline = !uiState.isOffline
                        )
                        IconButton(onClick = { viewModel.onEvent(HomeEvent.Load(userId, force = true)) }) {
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
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            StreetCanvasBackground(Modifier.matchParentSize())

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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Hero-карточка игрока в стиле Hassle HUD
                        uiState.user?.let { user ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.4f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                listOf(BrandGoldTint, CarbonSurface, ObsidianVioletBg)
                                            )
                                        )
                                        .padding(16.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            TagPill(
                                                text = "ИГРОК #${user.userId ?: userId}",
                                                background = StreetCrimson,
                                                contentColor = Color.White
                                            )
                                            Text(
                                                text = "@${user.login}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = BrandGoldBright
                                            )
                                        }
                                        Text(
                                            text = (user.nickname ?: "ГОСТЬ").uppercase(),
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = TextPrimary
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(AppIcons.Phone, contentDescription = null, modifier = Modifier.size(14.dp), tint = BrandGold)
                                                Text(
                                                    text = user.phone ?: "нет телефона",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(AppIcons.Server, contentDescription = null, modifier = Modifier.size(14.dp), tint = OnlineGreen)
                                                Text(
                                                    text = "Серверы: ${user.servers.ifBlank { "—" }}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Bento-сетка статистики (3 карточки)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GamingStatCard(
                                value = uiState.listings.size.toString(),
                                label = "Лоты",
                                accentColor = BrandGold,
                                tintColor = BrandGoldTint,
                                icon = AppIcons.Storefront,
                                modifier = Modifier.weight(1f)
                            )
                            GamingStatCard(
                                value = serversCount.toString(),
                                label = "Серверы",
                                accentColor = OnlineGreen,
                                tintColor = OnlineGreenTint,
                                icon = AppIcons.Server,
                                modifier = Modifier.weight(1f)
                            )
                            GamingStatCard(
                                value = totalViews.toString(),
                                label = "Просмотры",
                                accentColor = AccentViolet,
                                tintColor = AccentVioletTint,
                                icon = AppIcons.Eye,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (uiState.isOffline) {
                            StatusMessage(
                                message = "Нет сети — показаны сохранённые данные",
                                onRetry = { viewModel.onEvent(HomeEvent.Load(userId, force = true)) }
                            )
                        }

                        SectionCard(
                            title = "Мои объявления (${uiState.listings.size})",
                            eyebrow = "Личный кабинет",
                            icon = AppIcons.Storefront,
                            accentColor = BrandGold
                        ) {
                            if (uiState.listings.isEmpty()) {
                                EmptyState(
                                    message = "У вас пока нет активных лотов.\nРазместите первое объявление во вкладке «Продать».",
                                    icon = AppIcons.Storefront
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
}
