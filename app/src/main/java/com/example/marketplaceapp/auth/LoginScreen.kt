package com.example.marketplaceapp.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.ui.components.ServerChip
import com.example.marketplaceapp.ui.components.StatusMessage
import com.example.marketplaceapp.ui.icons.AppIcons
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
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            // Бренд-знак приложения
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.Storefront,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Marketplace",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (uiState.step == AuthStep.LOGIN) {
                        "Игровой маркетплейс объявлений"
                    } else {
                        "Создание аккаунта игрока"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                tonalElevation = 1.dp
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
                                text = "Вход в аккаунт",
                                style = MaterialTheme.typography.titleMedium
                            )
                            OutlinedTextField(
                                value = loginText,
                                onValueChange = { loginText = it.filter { ch -> ch.isLetterOrDigit() || ch in "_.-" } },
                                label = { Text("Логин") },
                                placeholder = { Text("ivan_2026") },
                                leadingIcon = {
                                    Icon(AppIcons.Profile, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                shape = fieldShape,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
                            )
                            OutlinedTextField(
                                value = passwordText,
                                onValueChange = { passwordText = it },
                                label = { Text("Пароль") },
                                leadingIcon = {
                                    Icon(AppIcons.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                shape = fieldShape,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    viewModel.onEvent(AuthEvent.SubmitLogin(loginText, passwordText))
                                },
                                enabled = !uiState.isLoading && loginText.isNotBlank() && passwordText.isNotBlank(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Text("Войти")
                                }
                            }
                            TextButton(
                                onClick = { viewModel.onEvent(AuthEvent.ShowRegister) },
                                enabled = !uiState.isLoading,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) { Text("Нет аккаунта? Зарегистрироваться") }
                        }

                        AuthStep.REGISTER -> {
                            Text(
                                text = "Регистрация",
                                style = MaterialTheme.typography.titleMedium
                            )
                            OutlinedTextField(
                                value = loginText,
                                onValueChange = { loginText = it.filter { ch -> ch.isLetterOrDigit() || ch in "_.-" } },
                                label = { Text("Логин *") },
                                placeholder = { Text("Латинские буквы, цифры, _ . -") },
                                leadingIcon = {
                                    Icon(AppIcons.Profile, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                shape = fieldShape,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
                            )
                            OutlinedTextField(
                                value = passwordText,
                                onValueChange = { passwordText = it },
                                label = { Text("Пароль (мин. ${AuthViewModel.MIN_PASSWORD_LENGTH} символов) *") },
                                leadingIcon = {
                                    Icon(AppIcons.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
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
                                    Icon(AppIcons.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                shape = fieldShape,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                supportingText = {
                                    if (confirmPasswordText.isNotBlank() && !passwordsMatch) {
                                        Text("Пароли не совпадают", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            )
                            OutlinedTextField(
                                value = regNickname,
                                onValueChange = { regNickname = it },
                                label = { Text("Игровой ник *") },
                                placeholder = { Text("Ivan_Popov") },
                                leadingIcon = {
                                    Icon(AppIcons.Gamepad, contentDescription = null, modifier = Modifier.size(18.dp))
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
                                    Icon(AppIcons.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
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
                                    Icon(AppIcons.Link, contentDescription = null, modifier = Modifier.size(18.dp))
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
                                    Icon(AppIcons.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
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
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text("Серверы *", style = MaterialTheme.typography.titleSmall)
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
                                ) { Text("Выбрать все") }
                                TextButton(
                                    onClick = { selectedServersText = "" },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Сбросить") }
                            }

                            Button(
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
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Text("Зарегистрироваться")
                                }
                            }
                            TextButton(
                                onClick = { viewModel.onEvent(AuthEvent.ShowLogin) },
                                enabled = !uiState.isLoading,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) { Text("Уже есть аккаунт? Войти") }
                        }

                        AuthStep.COMPLETE -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(strokeWidth = 2.5.dp)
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
