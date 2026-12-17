package com.example.marketplaceapp.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.initializer
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.ui.components.FestiveHeader
import com.example.marketplaceapp.ui.components.ServerChip
import com.example.marketplaceapp.ui.components.SnowfallBackground

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { FestiveHeader("Marketplace", "🎁 Игровой маркетплейс") },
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
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (uiState.step) {
                    AuthStep.LOGIN -> {
                        Text("🔐 Вход в приложение", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = loginText,
                            onValueChange = { loginText = it.filter { ch -> ch.isLetterOrDigit() || ch in "_.-" } },
                            label = { Text("Логин") },
                            placeholder = { Text("Например: ivan_2026") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
                        )
                        OutlinedTextField(
                            value = passwordText,
                            onValueChange = { passwordText = it },
                            label = { Text("Пароль") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        Button(
                            onClick = {
                                viewModel.onEvent(AuthEvent.SubmitLogin(loginText, passwordText))
                            },
                            enabled = !uiState.isLoading && loginText.isNotBlank() && passwordText.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("🔓 Войти")
                            }
                        }
                        TextButton(
                            onClick = { viewModel.onEvent(AuthEvent.ShowRegister) },
                            enabled = !uiState.isLoading
                        ) { Text("Нет аккаунта? Зарегистрироваться") }
                    }

                    AuthStep.REGISTER -> {
                        Text("📝 Регистрация", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Придумайте логин и пароль и заполните профиль",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        OutlinedTextField(
                            value = loginText,
                            onValueChange = { loginText = it.filter { ch -> ch.isLetterOrDigit() || ch in "_.-" } },
                            label = { Text("Логин *") },
                            placeholder = { Text("Латинские буквы, цифры, _ . -") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
                        )
                        OutlinedTextField(
                            value = passwordText,
                            onValueChange = { passwordText = it },
                            label = { Text("Пароль (мин. ${AuthViewModel.MIN_PASSWORD_LENGTH} символов) *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        OutlinedTextField(
                            value = confirmPasswordText,
                            onValueChange = { confirmPasswordText = it },
                            label = { Text("Подтвердите пароль *") },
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
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = regPhone,
                            onValueChange = { regPhone = it },
                            label = { Text("Телефон в игре *") },
                            placeholder = { Text("555-1234") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = regVk,
                            onValueChange = { regVk = it },
                            label = { Text("ВКонтакте (необязательно)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = regDiscord,
                            onValueChange = { regDiscord = it },
                            label = { Text("Discord (необязательно)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Text("🌍 Серверы *", style = MaterialTheme.typography.titleSmall)
                        ALL_SERVERS.chunked(3).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                onClick = { selectedServersText = ALL_SERVERS.joinToString(",") },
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
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("✅ Зарегистрироваться")
                            }
                        }
                        TextButton(
                            onClick = { viewModel.onEvent(AuthEvent.ShowLogin) },
                            enabled = !uiState.isLoading
                        ) { Text("← У меня уже есть аккаунт") }
                    }

                    AuthStep.COMPLETE -> {
                        CircularProgressIndicator()
                    }
                }

                uiState.error?.let { error ->
                    Text(
                        text = "❌ $error",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private val ALL_SERVERS: List<String> = (1..21).map { it.toString().padStart(2, '0') }
