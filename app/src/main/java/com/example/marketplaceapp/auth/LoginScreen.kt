package com.example.marketplaceapp.auth

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.ui.components.*
import com.example.marketplaceapp.ui.icons.AppIcons
import com.example.marketplaceapp.ui.theme.*
import com.example.marketplaceapp.util.GameServers

@Composable
fun LoginScreen(
    onLoginSuccess: (Long, String, String) -> Unit,
    viewModel: AuthViewModel = viewModel(factory = run {
        val app = LocalContext.current.applicationContext as MarketplaceApplication
        viewModelFactory {
            initializer {
                AuthViewModel(app.container.authRepository)
            }
        }
    })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var loginText by rememberSaveable { mutableStateOf("") }
    var passwordText by rememberSaveable { mutableStateOf("") }
    var confirmPasswordText by rememberSaveable { mutableStateOf("") }

    var regNickname by rememberSaveable { mutableStateOf("") }
    var regPhone by rememberSaveable { mutableStateOf("") }
    var regVk by rememberSaveable { mutableStateOf("") }
    var regDiscord by rememberSaveable { mutableStateOf("") }

    var selectedServersText by rememberSaveable { mutableStateOf("") }

    val selectedServers = remember(selectedServersText) {
        selectedServersText
            .split(',')
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toSet()
    }

    fun toggleServer(server: String) {
        val next = if (server in selectedServers) selectedServers - server else selectedServers + server
        selectedServersText = next.sorted().joinToString(",")
    }

    LaunchedEffect(uiState.step) {
        val user = uiState.user
        if (uiState.step == AuthStep.COMPLETE && user != null && user.userId != null) {
            onLoginSuccess(user.userId, user.nickname.orEmpty(), user.servers)
        }
    }

    val passwordsMatch = passwordText == confirmPasswordText
    val canRegister = !uiState.isLoading &&
        loginText.isNotBlank() &&
        passwordText.length >= AuthViewModel.MIN_PASSWORD_LENGTH &&
        passwordsMatch &&
        regNickname.isNotBlank() &&
        regPhone.isNotBlank() &&
        selectedServers.isNotEmpty()

    val fieldShape = RoundedCornerShape(12.dp)

    Scaffold(
        containerColor = ObsidianBg,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            StreetCanvasBackground(Modifier.matchParentSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MarketBrandCrest(compact = false)
                    LiveStatusPill(text = "LIVE", isOnline = true)
                }

                // Bento-полоса преимуществ платформы в стиле Hassle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GamingStatCard(
                        value = "21",
                        label = "Игровой сервер",
                        accentColor = BrandGold,
                        tintColor = BrandGoldTint,
                        icon = AppIcons.Server,
                        modifier = Modifier.weight(1f)
                    )
                    GamingStatCard(
                        value = "24/7",
                        label = "Рынок и чаты",
                        accentColor = OnlineGreen,
                        tintColor = OnlineGreenTint,
                        icon = AppIcons.Chat,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = CarbonSurface,
                    border = BorderStroke(1.dp, CarbonBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (uiState.step) {
                            AuthStep.LOGIN -> {
                                Text(
                                    text = "ВХОД В СИСТЕМУ",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Войдите под своим логином, чтобы управлять объявлениями и общаться на серверах.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                OutlinedTextField(
                                    value = loginText,
                                    onValueChange = {
                                        loginText = it.filter { ch -> ch.isLetterOrDigit() || ch in "_.-" }
                                        if (uiState.error != null) viewModel.onEvent(AuthEvent.ResetError)
                                    },
                                    label = { Text("Логин") },
                                    placeholder = { Text("ivan_2026") },
                                    leadingIcon = {
                                        Icon(AppIcons.Profile, contentDescription = null, modifier = Modifier.size(18.dp), tint = BrandGold)
                                    },
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
                                )
                                OutlinedTextField(
                                    value = passwordText,
                                    onValueChange = {
                                        passwordText = it
                                        if (uiState.error != null) viewModel.onEvent(AuthEvent.ResetError)
                                    },
                                    label = { Text("Пароль") },
                                    leadingIcon = {
                                        Icon(AppIcons.Lock, contentDescription = null, modifier = Modifier.size(18.dp), tint = BrandGold)
                                    },
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                                )
                                Spacer(Modifier.height(4.dp))
                                HasslePrimaryButton(
                                    text = "Войти на маркет",
                                    onClick = {
                                        viewModel.onEvent(AuthEvent.SubmitLogin(loginText, passwordText))
                                    },
                                    enabled = !uiState.isLoading && loginText.isNotBlank() && passwordText.isNotBlank(),
                                    isLoading = uiState.isLoading,
                                    icon = AppIcons.Storefront
                                )
                                TextButton(
                                    onClick = { viewModel.onEvent(AuthEvent.ShowRegister) },
                                    enabled = !uiState.isLoading,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text(
                                        text = "НЕТ АККАУНТА? СОЗДАТЬ ПРОФИЛЬ",
                                        style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
                                        color = BrandGoldBright
                                    )
                                }
                            }

                            AuthStep.REGISTER -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "РЕГИСТРАЦИЯ",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary
                                    )
                                    TagPill(text = "НОВЫЙ ИГРОК", background = AccentVioletTint, contentColor = AccentViolet)
                                }
                                OutlinedTextField(
                                    value = loginText,
                                    onValueChange = {
                                        loginText = it.filter { ch -> ch.isLetterOrDigit() || ch in "_.-" }
                                        if (uiState.error != null) viewModel.onEvent(AuthEvent.ResetError)
                                    },
                                    label = { Text("Логин *") },
                                    placeholder = { Text("Латинские буквы, цифры, _ . -") },
                                    leadingIcon = {
                                        Icon(AppIcons.Profile, contentDescription = null, modifier = Modifier.size(18.dp), tint = BrandGold)
                                    },
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
                                )
                                OutlinedTextField(
                                    value = passwordText,
                                    onValueChange = {
                                        passwordText = it
                                        if (uiState.error != null) viewModel.onEvent(AuthEvent.ResetError)
                                    },
                                    label = { Text("Пароль (мин. ${AuthViewModel.MIN_PASSWORD_LENGTH} символов) *") },
                                    leadingIcon = {
                                        Icon(AppIcons.Lock, contentDescription = null, modifier = Modifier.size(18.dp), tint = BrandGold)
                                    },
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                                )
                                OutlinedTextField(
                                    value = confirmPasswordText,
                                    onValueChange = { confirmPasswordText = it },
                                    label = { Text("Подтвердите пароль *") },
                                    leadingIcon = {
                                        Icon(AppIcons.Lock, contentDescription = null, modifier = Modifier.size(18.dp), tint = BrandGold)
                                    },
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    supportingText = {
                                        if (confirmPasswordText.isNotBlank() && !passwordsMatch) {
                                            Text("Пароли не совпадают", color = StreetCrimson)
                                        }
                                    }
                                )
                                OutlinedTextField(
                                    value = regNickname,
                                    onValueChange = { regNickname = it },
                                    label = { Text("Игровой ник *") },
                                    placeholder = { Text("Ivan_Popov") },
                                    leadingIcon = {
                                        Icon(AppIcons.Gamepad, contentDescription = null, modifier = Modifier.size(18.dp), tint = BrandGold)
                                    },
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = regPhone,
                                    onValueChange = { regPhone = it },
                                    label = { Text("Телефон в игре *") },
                                    placeholder = { Text("555-1234") },
                                    leadingIcon = {
                                        Icon(AppIcons.Phone, contentDescription = null, modifier = Modifier.size(18.dp), tint = BrandGold)
                                    },
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = regVk,
                                    onValueChange = { regVk = it },
                                    label = { Text("ВКонтакте (необязательно)") },
                                    leadingIcon = {
                                        Icon(AppIcons.Link, contentDescription = null, modifier = Modifier.size(18.dp), tint = AccentCyan)
                                    },
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = regDiscord,
                                    onValueChange = { regDiscord = it },
                                    label = { Text("Discord (необязательно)") },
                                    leadingIcon = {
                                        Icon(AppIcons.Chat, contentDescription = null, modifier = Modifier.size(18.dp), tint = AccentViolet)
                                    },
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Server,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = BrandGold
                                    )
                                    Text(
                                        text = "ВЫБЕРИТЕ ВАШИ СЕРВЕРЫ *",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = TextPrimary
                                    )
                                }
                                GameServers.ALL.chunked(3).forEach { row ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        row.forEach { server ->
                                            ServerChip(
                                                server = server,
                                                selected = server in selectedServers,
                                                onClick = { toggleServer(server) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TextButton(
                                        onClick = { selectedServersText = GameServers.ALL.joinToString(",") },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Выбрать все", color = BrandGold) }
                                    TextButton(
                                        onClick = { selectedServersText = "" },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Сбросить", color = TextSecondary) }
                                }

                                HasslePrimaryButton(
                                    text = "Зарегистрироваться",
                                    onClick = {
                                        viewModel.onEvent(
                                            AuthEvent.SubmitRegistration(
                                                login = loginText,
                                                password = passwordText,
                                                confirmPassword = confirmPasswordText,
                                                nickname = regNickname,
                                                phone = regPhone,
                                                vkLink = regVk.ifBlank { null },
                                                discord = regDiscord.ifBlank { null },
                                                servers = selectedServers.sorted().joinToString(",")
                                            )
                                        )
                                    },
                                    enabled = canRegister,
                                    isLoading = uiState.isLoading
                                )
                                TextButton(
                                    onClick = { viewModel.onEvent(AuthEvent.ShowLogin) },
                                    enabled = !uiState.isLoading,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text(
                                        text = "УЖЕ ЕСТЬ АККАУНТ? ВОЙТИ",
                                        style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
                                        color = TextSecondary
                                    )
                                }
                            }

                            AuthStep.COMPLETE -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(strokeWidth = 2.5.dp, color = BrandGold)
                                }
                            }
                        }
                    }
                }

                uiState.error?.let { error ->
                    StatusMessage(message = error, isError = true)
                }
            }
        }
    }
}
