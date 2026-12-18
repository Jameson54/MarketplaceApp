package com.example.marketplaceapp.create

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.example.marketplaceapp.data.model.PropertyCategories
import com.example.marketplaceapp.ui.components.ScreenTopBarTitle
import com.example.marketplaceapp.ui.components.SectionCard
import com.example.marketplaceapp.ui.components.StatusMessage
import com.example.marketplaceapp.ui.icons.AppIcons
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
    val fieldShape = RoundedCornerShape(12.dp)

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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { ScreenTopBarTitle("Новое объявление", "Заполните параметры") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = AppIcons.ArrowBack,
                                contentDescription = "Назад",
                                modifier = Modifier.size(22.dp)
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(title = "Категория и сервер", icon = AppIcons.Catalog) {
                ExposedDropdownMenuBox(
                    expanded = expandedCategory,
                    onExpandedChange = { expandedCategory = !expandedCategory }
                ) {
                    OutlinedTextField(
                        value = PropertyCategories.label(selectedCategory),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Категория") },
                        leadingIcon = {
                            Icon(
                                imageVector = AppIcons.forCategory(selectedCategory),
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
                        onDismissRequest = { expandedCategory = false }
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
                                    selectedCategory = category.key
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                ExposedDropdownMenuBox(
                    expanded = expandedServer,
                    onExpandedChange = { expandedServer = !expandedServer }
                ) {
                    OutlinedTextField(
                        value = "Сервер $selectedServer",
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
                                    selectedServer = server
                                    expandedServer = false
                                }
                            )
                        }
                    }
                }
            }

            SectionCard(title = "Описание", icon = AppIcons.Edit) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") },
                    placeholder = { Text("Например: Дом с гаражом") },
                    shape = fieldShape,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание") },
                    shape = fieldShape,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = PriceFormatter.format(it) },
                    label = { Text("Цена") },
                    placeholder = { Text("100.000.000") },
                    shape = fieldShape,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        Text("Итого: ${PriceFormatter.display(priceText)}")
                    }
                )
            }

            SectionCard(title = "Медиа (необязательно)", icon = AppIcons.Image) {
                if (mediaUri != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (mediaType == "video") AppIcons.Video else AppIcons.Image,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (mediaType == "video") "Видео прикреплено" else "Фото прикреплено",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        TextButton(onClick = {
                            mediaUri = null
                            mediaType = null
                        }) {
                            Text("Удалить", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                OutlinedButton(
                    onClick = { mediaLauncher.launch("*/*") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = AppIcons.Image,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (mediaUri == null) "Прикрепить фото или видео" else "Заменить файл")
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
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Опубликовать объявление")
                }
            }

            if (!canSubmit && priceText.isNotBlank() && price <= 0.0) {
                StatusMessage(message = "Введите цену больше нуля", isError = true)
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
