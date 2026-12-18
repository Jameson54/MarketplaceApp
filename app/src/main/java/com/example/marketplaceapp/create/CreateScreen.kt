package com.example.marketplaceapp.create

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.data.model.PropertyCategories
import com.example.marketplaceapp.ui.components.FestiveHeader
import com.example.marketplaceapp.ui.components.SectionCard
import com.example.marketplaceapp.ui.components.SnowfallBackground
import com.example.marketplaceapp.ui.components.StatusMessage
import com.example.marketplaceapp.util.GameServers
import com.example.marketplaceapp.util.PriceFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateScreen(
    userId: Long,
    onSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: CreateViewModel = viewModel(factory = run {
        val app = LocalContext.current.applicationContext as MarketplaceApplication
        viewModelFactory {
            initializer { CreateViewModel(app.container.listingRepository) }
        }
    })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val app = LocalContext.current.applicationContext as MarketplaceApplication

    var mediaUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var mediaType by rememberSaveable { mutableStateOf<String?>(null) }

    val mediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            mediaType = app.container.mediaFileHelper.detectMediaType(uri)
            mediaUri = uri
        }
    }

    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var priceText by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(PropertyCategories.HOUSE) }
    var selectedServer by rememberSaveable { mutableStateOf(GameServers.DEFAULT) }
    var expandedCategory by rememberSaveable { mutableStateOf(false) }
    var expandedServer by rememberSaveable { mutableStateOf(false) }

    val price = remember(priceText) {
        runCatching { PriceFormatter.parse(priceText) }.getOrDefault(0.0)
    }
    val canSubmit = title.isNotBlank() && description.isNotBlank() && price > 0.0

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.onEvent(CreateEvent.ResetState)
            onSuccess()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(message = error)
            viewModel.onEvent(CreateEvent.ClearError)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { FestiveHeader("Новое объявление", "🎁 Заполните данные") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("← Назад") }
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionCard(title = "Категория и сервер") {
                    ExposedDropdownMenuBox(
                        expanded = expandedCategory,
                        onExpandedChange = { expandedCategory = !expandedCategory }
                    ) {
                        OutlinedTextField(
                            value = PropertyCategories.display(selectedCategory),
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
                            onDismissRequest = { expandedCategory = false }
                        ) {
                            PropertyCategories.all.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text("${category.emoji} ${category.label}") },
                                    onClick = {
                                        selectedCategory = category.key
                                        expandedCategory = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    ExposedDropdownMenuBox(
                        expanded = expandedServer,
                        onExpandedChange = { expandedServer = !expandedServer }
                    ) {
                        OutlinedTextField(
                            value = "🌐 $selectedServer",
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
                            GameServers.ALL.forEach { server ->
                                DropdownMenuItem(
                                    text = { Text("🌐 $server") },
                                    onClick = {
                                        selectedServer = server
                                        expandedServer = false
                                    }
                                )
                            }
                        }
                    }
                }

                SectionCard(title = "Описание") {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Название") },
                        placeholder = { Text("Например: Дача с баней") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Описание") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = PriceFormatter.format(it) },
                        label = { Text("Цена") },
                        placeholder = { Text("100.000.000") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        supportingText = {
                            Text("Цена: ${PriceFormatter.display(priceText)}")
                        }
                    )
                }

                SectionCard(title = "Фото / видео (необязательно)") {
                    if (mediaUri != null) {
                        Text(
                            text = if (mediaType == "video") "🎬 Видео выбрано" else "🖼 Фото выбрано",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = {
                            mediaUri = null
                            mediaType = null
                        }) { Text("❌ Удалить", color = MaterialTheme.colorScheme.error) }
                    }
                    Button(
                        onClick = { mediaLauncher.launch("*/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (mediaUri == null) "📎 Прикрепить файл" else "🔄 Заменить файл")
                    }
                }

                Button(
                    onClick = {
                        viewModel.onEvent(
                            CreateEvent.CreateListing(
                                userId = userId,
                                title = title,
                                description = description,
                                price = price,
                                priceDisplay = PriceFormatter.display(priceText),
                                category = selectedCategory,
                                server = selectedServer,
                                mediaUri = mediaUri,
                                mediaType = mediaType
                            )
                        )
                    },
                    enabled = !uiState.isLoading && canSubmit,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("📤 Опубликовать")
                    }
                }

                if (!canSubmit && priceText.isNotBlank() && price <= 0.0) {
                    StatusMessage(message = "Введите цену больше нуля", isError = true)
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
