package com.example.marketplaceapp.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marketplaceapp.MarketplaceApplication
import com.example.marketplaceapp.ui.components.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userId: Long,
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = run {
        val app = LocalContext.current.applicationContext as MarketplaceApplication
        viewModelFactory {
            initializer { SettingsViewModel(app.container.settingsRepository) }
        }
    })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showPasswordDialog by rememberSaveable { mutableStateOf(false) }
    var oldPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(userId) {
        viewModel.onEvent(SettingsEvent.Load(userId))
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            showPasswordDialog = false
            oldPassword = ""
            newPassword = ""
            confirmPassword = ""
            viewModel.onEvent(SettingsEvent.ResetSuccess)
        }
    }

    val nextChangeMillis = uiState.lastPasswordChange?.plus(
        SettingsViewModel.PASSWORD_COOLDOWN_DAYS * DAY_IN_MILLIS
    ) ?: (System.currentTimeMillis() + uiState.daysLeft.toLong() * DAY_IN_MILLIS)
    val nextChangeDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        .format(Date(nextChangeMillis))

    val passwordsMatch =
        (!uiState.hasPassword || oldPassword.isNotBlank()) &&
            newPassword == confirmPassword &&
            newPassword.length >= SettingsViewModel.MIN_PASSWORD_LENGTH

    Scaffold(
        topBar = {
            TopAppBar(
                title = { FestiveHeader("Настройки", "⚙️ Безопасность аккаунта") },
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

            when {
                uiState.isLoading && uiState.lastPasswordChange == null -> {
                    LoadingBox()
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionCard(title = "Безопасность") {
                            Text(
                                text = when {
                                    !uiState.hasPassword ->
                                        "Пароль ещё не установлен — задайте его"
                                    uiState.canChangePassword -> "Пароль можно сменить сейчас"
                                    else ->
                                        "Следующая смена через ${uiState.daysLeft} дн. ($nextChangeDate)"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (!uiState.hasPassword || uiState.canChangePassword) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    oldPassword = ""
                                    newPassword = ""
                                    confirmPassword = ""
                                    showPasswordDialog = true
                                },
                                enabled = !uiState.isLoading && uiState.canChangePassword,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (uiState.hasPassword) "🔑 Сменить пароль"
                                    else "🔑 Установить пароль"
                                )
                            }
                        }

                        SectionCard(title = "Приложение") {
                            InfoRow("🎄 Палитра", "Новогодняя")
                            InfoRow("❄ Снегопад", "Включён")
                        }

                        uiState.error?.let { error ->
                            StatusMessage(
                                message = error,
                                isError = true,
                                onRetry = { viewModel.onEvent(SettingsEvent.Load(userId)) }
                            )
                        }
                    }
                }
            }

            if (showPasswordDialog) {
                AlertDialog(
                    onDismissRequest = { showPasswordDialog = false },
                    title = { Text("Смена пароля") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (uiState.hasPassword) {
                                OutlinedTextField(
                                    value = oldPassword,
                                    onValueChange = { oldPassword = it },
                                    label = { Text("Текущий пароль") },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                                )
                            } else {
                                Text(
                                    text = "Пароль ещё не установлен — задайте его для входа.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text("Новый пароль") },
                                placeholder = { Text("Мин. ${SettingsViewModel.MIN_PASSWORD_LENGTH} символов") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text("Подтвердите пароль") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )
                            if (confirmPassword.isNotBlank() && newPassword != confirmPassword) {
                                Text(
                                    text = "❌ Пароли не совпадают",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.onEvent(
                                    SettingsEvent.ChangePassword(userId, oldPassword, newPassword)
                                )
                            },
                            enabled = passwordsMatch && !uiState.isLoading
                        ) { Text("Сохранить") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPasswordDialog = false }) { Text("Отмена") }
                    }
                )
            }
        }
    }
}

private const val DAY_IN_MILLIS = 24L * 60 * 60 * 1000
