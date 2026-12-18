package com.example.marketplaceapp.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.marketplaceapp.ui.icons.AppIcons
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { ScreenTopBarTitle("Настройки", "Безопасность аккаунта") },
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading && uiState.lastPasswordChange == null -> {
                    LoadingBox()
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionCard(title = "Безопасность", icon = AppIcons.Shield) {
                            Text(
                                text = when {
                                    !uiState.hasPassword ->
                                        "Пароль ещё не установлен — задайте его для защиты аккаунта."
                                    uiState.canChangePassword ->
                                        "Смена пароля доступна сейчас."
                                    else ->
                                        "Следующая смена пароля будет доступна через ${uiState.daysLeft} дн. ($nextChangeDate)."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (!uiState.hasPassword || uiState.canChangePassword) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    oldPassword = ""
                                    newPassword = ""
                                    confirmPassword = ""
                                    showPasswordDialog = true
                                },
                                enabled = !uiState.isLoading && uiState.canChangePassword,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (uiState.hasPassword) "Сменить пароль" else "Установить пароль")
                            }
                        }

                        SectionCard(title = "О приложении", icon = AppIcons.Settings) {
                            InfoRow("Оформление", "Адаптивное (система)")
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            InfoRow("Офлайн-кэш", "Room + DataStore")
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            InfoRow("Версия", "1.0")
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
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (uiState.hasPassword) {
                                OutlinedTextField(
                                    value = oldPassword,
                                    onValueChange = { oldPassword = it },
                                    label = { Text("Текущий пароль") },
                                    shape = RoundedCornerShape(12.dp),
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
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text("Подтвердите пароль") },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )
                            if (confirmPassword.isNotBlank() && newPassword != confirmPassword) {
                                Text(
                                    text = "Пароли не совпадают",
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
