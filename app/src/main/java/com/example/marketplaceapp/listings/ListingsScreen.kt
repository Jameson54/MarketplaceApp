package com.example.marketplaceapp.listings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.data.model.PropertyCategories
import com.example.marketplaceapp.ui.components.*
import com.example.marketplaceapp.ui.icons.AppIcons
import com.example.marketplaceapp.ui.theme.*
import com.example.marketplaceapp.util.GameServers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingsScreen(
    userId: Long,
    viewModel: ListingsViewModel = viewModel(factory = run {
        val app = LocalContext.current.applicationContext as MarketplaceApplication
        viewModelFactory {
            initializer { ListingsViewModel(app.container.listingRepository) }
        }
    })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var expandedServer by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(message = error)
            viewModel.onEvent(ListingsEvent.ClearError)
        }
    }

    val categoryLabel = PropertyCategories.label(uiState.selectedCategory)
    val categoryIcon = AppIcons.forCategory(uiState.selectedCategory)
    val categoryColor = categoryAccentColor(uiState.selectedCategory)

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        ScreenTopBarTitle(
                            title = "Каталог рынка",
                            subtitle = "Сервер ${uiState.selectedServer} • $categoryLabel"
                        )
                    },
                    actions = {
                        IconButton(onClick = { viewModel.onEvent(ListingsEvent.Refresh(force = true)) }) {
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
            StreetCanvasBackground(
                modifier = Modifier.matchParentSize(),
                accentGlow = categoryColor
            )

            Column(modifier = Modifier.fillMaxSize()) {
                // Горизонтальная лента цветных категорий
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = PropertyCategories.all,
                        key = { it.key }
                    ) { category ->
                        val selected = category.key == uiState.selectedCategory
                        val accent = categoryAccentColor(category.key)
                        val tint = categoryTintColor(category.key)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.onEvent(ListingsEvent.SelectCategory(category.key))
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) tint else CarbonSurface,
                            border = BorderStroke(1.dp, if (selected) accent else CarbonBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.forCategory(category.key),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selected) accent else TextSecondary
                                )
                                Text(
                                    text = category.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = if (selected) accent else TextPrimary
                                )
                            }
                        }
                    }
                }

                // Выбор сервера + счётчик лотов
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        ExposedDropdownMenuBox(
                            expanded = expandedServer,
                            onExpandedChange = { expandedServer = !expandedServer }
                        ) {
                            OutlinedTextField(
                                value = "СЕРВЕР ${uiState.selectedServer}",
                                onValueChange = {},
                                readOnly = true,
                                leadingIcon = {
                                    Icon(
                                        imageVector = AppIcons.Server,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = BrandGold
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedServer)
                                },
                                shape = RoundedCornerShape(12.dp),
                                textStyle = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedServer,
                                onDismissRequest = { expandedServer = false },
                                modifier = Modifier.heightIn(max = 300.dp)
                            ) {
                                GameServers.ALL.forEach { server ->
                                    DropdownMenuItem(
                                        text = { Text("Сервер $server") },
                                        onClick = {
                                            viewModel.onEvent(ListingsEvent.SelectServer(server))
                                            expandedServer = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    TagPill(
                        text = "${uiState.listings.size} ЛОТОВ",
                        background = BrandGoldTint,
                        contentColor = BrandGoldBright
                    )
                }

                if (uiState.isOffline) {
                    StatusMessage(
                        message = "Нет сети — показаны сохранённые объявления",
                        onRetry = { viewModel.onEvent(ListingsEvent.Refresh(force = true)) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        uiState.isLoading && uiState.listings.isEmpty() -> {
                            LoadingBox()
                        }
                        uiState.listings.isEmpty() -> {
                            EmptyState(
                                message = "На сервере ${uiState.selectedServer} пока нет объявлений\nв категории «$categoryLabel»",
                                icon = categoryIcon,
                                accentColor = categoryColor
                            )
                        }
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(
                                    items = uiState.listings,
                                    key = { listing -> listing.id ?: listing.hashCode().toLong() }
                                ) { listing ->
                                    ListingCard(
                                        listing = listing,
                                        showSeller = true,
                                        showDeleteButton = false,
                                        onCardClick = { listingId ->
                                            viewModel.onEvent(ListingsEvent.RecordView(listingId, userId))
                                        }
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
