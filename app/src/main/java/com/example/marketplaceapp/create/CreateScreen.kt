package com.example.marketplaceapp.create

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.marketplaceapp.data.model.PropertyCategories
import com.example.marketplaceapp.ui.components.*
import com.example.marketplaceapp.ui.icons.AppIcons
import com.example.marketplaceapp.ui.theme.*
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
    var expandedServer by rememberSaveable { mutableStateOf(false) }

    val price = remember(priceText) {
        runCatching { PriceFormatter.parse(priceText) }.getOrDefault(0.0)
    }
    val canSubmit = title.isNotBlank() && description.isNotBlank() && price > 0.0
    val fieldShape = RoundedCornerShape(12.dp)
    val categoryColor = categoryAccentColor(selectedCategory)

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
        containerColor = ObsidianBg,
        topBar = {
            Column {
                TopAppBar(
                    title = { ScreenTopBarTitle("Новый лот", "Размещение на рынке") },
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SectionCard(
                    title = "Категория и сервер",
                    eyebrow = "Шаг 1",
                    icon = AppIcons.Catalog,
                    accentColor = categoryColor
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(PropertyCategories.all, key = { it.key }) { cat ->
                            val selected = cat.key == selectedCategory
                            val accent = categoryAccentColor(cat.key)
                            val tint = categoryTintColor(cat.key)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedCategory = cat.key },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) tint else CarbonElevated,
                                border = BorderStroke(1.dp, if (selected) accent else CarbonBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = AppIcons.forCategory(cat.key),
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = if (selected) accent else TextSecondary
                                    )
                                    Text(
                                        text = cat.label.uppercase(),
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

                    Spacer(Modifier.height(12.dp))

                    ExposedDropdownMenuBox(
                        expanded = expandedServer,
                        onExpandedChange = { expandedServer = !expandedServer }
                    ) {
                        OutlinedTextField(
                            value = "СЕРВЕР $selectedServer",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Игровой сервер") },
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

                SectionCard(
                    title = "Описание и цена",
                    eyebrow = "Шаг 2",
                    icon = AppIcons.Edit,
                    accentColor = BrandGold
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Название") },
                        placeholder = { Text("Например: Особняк на Рублёвке") },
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
                            Text(
                                text = "К ПОКАЗУ: ${PriceFormatter.display(priceText)}",
                                color = BrandGoldBright,
                                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic)
                            )
                        }
                    )
                }

                SectionCard(
                    title = "Медиафайлы",
                    eyebrow = "Опционально",
                    icon = AppIcons.Image,
                    accentColor = AccentViolet
                ) {
                    if (mediaUri != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TagPill(
                                text = if (mediaType == "video") "ВИДЕО ВЫБРАНО" else "ФОТО ВЫБРАНО",
                                background = AccentVioletTint,
                                contentColor = AccentViolet,
                                icon = if (mediaType == "video") AppIcons.Video else AppIcons.Image
                            )
                            TextButton(onClick = {
                                mediaUri = null
                                mediaType = null
                            }) {
                                Text("УДАЛИТЬ", color = StreetCrimson)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedButton(
                        onClick = { mediaLauncher.launch("*/*") },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.Image,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = AccentViolet
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (mediaUri == null) "ПРИКРЕПИТЬ ФОТО / ВИДЕО" else "ЗАМЕНИТЬ ФАЙЛ",
                            style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
                            color = TextPrimary
                        )
                    }
                }

                HasslePrimaryButton(
                    text = "Опубликовать объявление",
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
                    isLoading = uiState.isLoading,
                    icon = AppIcons.Add
                )

                if (!canSubmit && priceText.isNotBlank() && price <= 0.0) {
                    StatusMessage(message = "Введите цену больше нуля", isError = true)
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
