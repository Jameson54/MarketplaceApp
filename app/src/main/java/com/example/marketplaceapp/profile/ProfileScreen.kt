package com.example.marketplaceapp.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.data.api.RetrofitClient
import com.example.marketplaceapp.ui.components.*
import com.example.marketplaceapp.ui.icons.AppIcons
import com.example.marketplaceapp.ui.theme.*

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
    val snackbarHostState = remember { SnackbarHostState() }

    val avatarLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onEvent(ProfileEvent.UploadAvatar(userId, uri))
        }
    }

    LaunchedEffect(userId) {
        viewModel.onEvent(ProfileEvent.LoadProfile(userId, force = false))
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(message = error)
            viewModel.onEvent(ProfileEvent.ClearError)
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            Column {
                TopAppBar(
                    title = { ScreenTopBarTitle("Профиль игрока", "Карточка и управление") },
                    actions = {
                        IconButton(onClick = { viewModel.onEvent(ProfileEvent.LoadProfile(userId, force = true)) }) {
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
                accentGlow = AccentViolet
            )

            val user = uiState.user
            when {
                uiState.isLoading && user == null -> {
                    LoadingBox()
                }
                user == null -> {
                    StatusMessage(
                        message = uiState.error ?: "Не удалось загрузить профиль",
                        isError = uiState.error != null,
                        onRetry = { viewModel.onEvent(ProfileEvent.LoadProfile(userId, force = true)) },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                }
                else -> {
                    val avatarModel = remember(user.avatarUrl, uiState.avatarVersion) {
                        user.avatarUrl?.takeIf { it.isNotBlank() }?.let { raw ->
                            val base = "${RetrofitClient.BASE_URL}${raw.trimStart('/')}"
                            if (uiState.avatarVersion > 0L) "$base?v=${uiState.avatarVersion}" else base
                        }
                    }
                    val serversCount = remember(user.servers) {
                        user.servers.split(',').count { it.isNotBlank() }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Hero карточка с золотой рамкой аватара
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(BrandGoldTint.copy(alpha = 0.85f), CarbonSurface)
                                        )
                                    )
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clickable { avatarLauncher.launch("image/*") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (avatarModel != null) {
                                        AsyncImage(
                                            model = avatarModel,
                                            contentDescription = "Аватар",
                                            modifier = Modifier
                                                .size(96.dp)
                                                .clip(CircleShape)
                                                .border(2.5.dp, BrandGold, CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(96.dp)
                                                .clip(CircleShape)
                                                .background(CarbonElevated)
                                                .border(2.5.dp, BrandGold, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = AppIcons.Profile,
                                                contentDescription = "Аватар",
                                                modifier = Modifier.size(42.dp),
                                                tint = BrandGold
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(BrandGold)
                                            .border(2.dp, CarbonSurface, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.Camera,
                                            contentDescription = "Сменить фото",
                                            modifier = Modifier.size(15.dp),
                                            tint = TextOnGold
                                        )
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = (user.nickname ?: "ГОСТЬ").uppercase(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TagPill(
                                        text = "ID #${user.userId ?: userId}",
                                        background = StreetCrimson,
                                        contentColor = Color.White
                                    )
                                    TagPill(
                                        text = "@${user.login}",
                                        background = CarbonElevated,
                                        contentColor = BrandGoldBright
                                    )
                                }
                                if (uiState.isUpdating) {
                                    Spacer(Modifier.height(10.dp))
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = BrandGold
                                    )
                                }
                            }
                        }

                        // Bento-статистика профиля
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GamingStatCard(
                                value = uiState.myListingsCount.toString(),
                                label = "Объявления",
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
                        }

                        if (uiState.isOffline) {
                            StatusMessage(
                                message = "Нет сети — показаны сохранённые данные",
                                onRetry = { viewModel.onEvent(ProfileEvent.LoadProfile(userId, force = true)) }
                            )
                        }

                        SectionCard(
                            title = "Контакты",
                            eyebrow = "Связь",
                            icon = AppIcons.Phone,
                            accentColor = AccentCyan
                        ) {
                            InfoRow("Телефон", user.phone ?: "не указан", icon = AppIcons.Phone, accentColor = AccentCyan)
                            HorizontalDivider(color = CarbonBorderSubtle)
                            InfoRow("ВКонтакте", user.vkLink ?: "не указан", icon = AppIcons.Link, accentColor = AccentCyan)
                            HorizontalDivider(color = CarbonBorderSubtle)
                            InfoRow("Discord", user.discord ?: "не указан", icon = AppIcons.Chat, accentColor = AccentViolet)
                        }

                        SectionCard(
                            title = "Игровая информация",
                            eyebrow = "Аккаунт",
                            icon = AppIcons.Gamepad,
                            accentColor = BrandGold
                        ) {
                            InfoRow("Серверы", user.servers.ifBlank { "не выбраны" }, icon = AppIcons.Server, accentColor = OnlineGreen)
                            HorizontalDivider(color = CarbonBorderSubtle)
                            InfoRow("Логин", user.login, icon = AppIcons.Profile, accentColor = BrandGold)
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = CarbonSurface,
                            border = BorderStroke(1.dp, CarbonBorder)
                        ) {
                            Column {
                                ProfileActionRow(
                                    title = "Редактировать профиль",
                                    icon = AppIcons.Edit,
                                    accentColor = BrandGold,
                                    onClick = onEditClick
                                )
                                HorizontalDivider(color = CarbonBorderSubtle)
                                ProfileActionRow(
                                    title = "Чат по серверам",
                                    icon = AppIcons.Chat,
                                    accentColor = OnlineGreen,
                                    onClick = onChatClick
                                )
                                HorizontalDivider(color = CarbonBorderSubtle)
                                ProfileActionRow(
                                    title = "Настройки и пароль",
                                    icon = AppIcons.Settings,
                                    accentColor = AccentViolet,
                                    onClick = onSettingsClick
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onLogout,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StreetCrimson.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = StreetCrimson
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ВЫЙТИ ИЗ АККАУНТА",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = StreetCrimson
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileActionRow(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accentColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = accentColor
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = AppIcons.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = TextSecondary
        )
    }
}
