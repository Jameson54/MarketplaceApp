package com.example.marketplaceapp.listings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.marketplaceapp.data.model.PropertyCategories
import com.example.marketplaceapp.ui.components.*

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
    val servers = remember { (1..21).map { it.toString().padStart(2, '0') } }

    var expandedCategory by rememberSaveable { mutableStateOf(false) }
    var expandedServer by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(message = error)
        }
    }

    val categoryLabel = buildString {
        append(PropertyCategories.emoji(uiState.selectedCategory))
        append(' ')
        append(PropertyCategories.label(uiState.selectedCategory))
    }.ifBlank { PropertyCategories.label(uiState.selectedCategory) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    FestiveHeader(
                        title = "Объявления",
                        subtitle = "🎄 Сервер ${uiState.selectedServer} — $categoryLabel"
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(ListingsEvent.Refresh) }) {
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

            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory)
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedCategory,
                                onDismissRequest = { expandedCategory = false },
                                modifier = Modifier
                                    .heightIn(max = 240.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                PropertyCategories.all.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text("${category.emoji} ${category.label}") },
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
                                value = "🌐 ${uiState.selectedServer}",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Сервер") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedServer)
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedServer,
                                onDismissRequest = { expandedServer = false },
                                modifier = Modifier.heightIn(max = 300.dp)
                            ) {
                                servers.forEach { server ->
                                    DropdownMenuItem(
                                        text = { Text("🌐 $server") },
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
                        onRetry = { viewModel.onEvent(ListingsEvent.Refresh) }
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        uiState.isLoading && uiState.listings.isEmpty() -> {
                            LoadingBox()
                        }
                        uiState.listings.isEmpty() -> {
                            EmptyState(
                                message = "На сервере ${uiState.selectedServer} нет объявлений\nв категории «${categoryLabel}»"
                            )
                        }
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    Text(
                                        text = "Найдено: ${uiState.listings.size}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                items(uiState.listings) { listing ->
                                    ListingCard(
                                        listing = listing,
                                        showSeller = true,
                                        showDeleteButton = false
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
