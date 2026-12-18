package com.example.marketplaceapp.listings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.data.model.PropertyCategories
import com.example.marketplaceapp.ui.components.*
import com.example.marketplaceapp.ui.icons.AppIcons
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

    var expandedCategory by rememberSaveable { mutableStateOf(false) }
    var expandedServer by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(message = error)
            viewModel.onEvent(ListingsEvent.ClearError)
        }
    }

    val categoryLabel = PropertyCategories.label(uiState.selectedCategory)
    val categoryIcon = AppIcons.forCategory(uiState.selectedCategory)
    val fieldShape = RoundedCornerShape(12.dp)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        ScreenTopBarTitle(
                            title = "Каталог",
                            subtitle = "Сервер ${uiState.selectedServer} • $categoryLabel"
                        )
                    },
                    actions = {
                        IconButton(onClick = { viewModel.onEvent(ListingsEvent.Refresh(force = true)) }) {
                            Icon(
                                imageVector = AppIcons.Refresh,
                                contentDescription = "Обновить",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    ExposedDropdownMenuBox(
                        expanded = expandedCategory,
                        onExpandedChange = { expandedCategory = !expandedCategory }
                    ) {
                        OutlinedTextField(
                            value = categoryLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Категория") },
                            leadingIcon = {
                                Icon(
                                    imageVector = categoryIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory)
                            },
                            shape = fieldShape,
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedCategory,
                            onDismissRequest = { expandedCategory = false },
                            modifier = Modifier.heightIn(max = 260.dp)
                        ) {
                            PropertyCategories.all.forEach { category ->
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(
                                            imageVector = AppIcons.forCategory(category.key),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    text = { Text(category.label) },
                                    onClick = {
                                        viewModel.onEvent(ListingsEvent.SelectCategory(category.key))
                                        expandedCategory = false
                                    }
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    ExposedDropdownMenuBox(
                        expanded = expandedServer,
                        onExpandedChange = { expandedServer = !expandedServer }
                    ) {
                        OutlinedTextField(
                            value = "S-${uiState.selectedServer}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Сервер") },
                            leadingIcon = {
                                Icon(
                                    imageVector = AppIcons.Server,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedServer)
                            },
                            shape = fieldShape,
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
            }

            if (uiState.isOffline) {
                StatusMessage(
                    message = "Нет сети — показаны сохранённые объявления",
                    onRetry = { viewModel.onEvent(ListingsEvent.Refresh(force = true)) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading && uiState.listings.isEmpty() -> {
                        LoadingBox()
                    }
                    uiState.listings.isEmpty() -> {
                        EmptyState(
                            message = "На сервере ${uiState.selectedServer} нет объявлений\nв категории «$categoryLabel»",
                            icon = categoryIcon
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item(key = "count_header") {
                                Text(
                                    text = "Найдено: ${uiState.listings.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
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
