package com.example.marketplaceapp.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketplaceapp.data.Result
import com.example.marketplaceapp.data.model.RegisterUserRequest
import com.example.marketplaceapp.data.model.UserDto
import com.example.marketplaceapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthStep {
    LOGIN,
    REGISTER,
    COMPLETE
}

data class AuthUiState(
    val isLoading: Boolean = false,
    val step: AuthStep = AuthStep.LOGIN,
    val userId: Long? = null,
    val user: UserDto? = null,
    val error: String? = null,
    val info: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val effects: SharedFlow<String> = _effects.asSharedFlow()

    private fun sendEffect(message: String) {
        _effects.tryEmit(message)
    }

    private fun validateLogin(login: String): String? {
        if (login.length < MIN_LOGIN_LENGTH) {
            return "Логин должен быть минимум $MIN_LOGIN_LENGTH символа"
        }
        if (!login.matches(LOGIN_REGEX)) {
            return "Логин: латинские буквы, цифры, точка, дефис и _"
        }
        return null
    }

    private fun login(login: String, password: String) {
        val normalizedLogin = login.trim()
        val validationError = validateLogin(normalizedLogin)
            ?: if (password.length < MIN_PASSWORD_LENGTH) {
                "Пароль минимум $MIN_PASSWORD_LENGTH символов"
            } else null
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            sendEffect(validationError)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = authRepository.login(normalizedLogin, password)) {
                is Result.Success -> {
                    val body = result.data
                    if (body.success && body.user != null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                user = body.user,
                                userId = body.user.userId,
                                step = AuthStep.COMPLETE
                            )
                        }
                        sendEffect("Добро пожаловать!")
                    } else {
                        _uiState.update { it.copy(isLoading = false, error = body.message) }
                        sendEffect(body.message)
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                    sendEffect(result.message)
                }
            }
        }
    }

    private fun register(
        login: String,
        password: String,
        confirmPassword: String,
        nickname: String,
        phone: String,
        vkLink: String?,
        discord: String?,
        servers: String
    ) {
        val normalizedLogin = login.trim()
        val error = validateLogin(normalizedLogin)
            ?: when {
                password.length < MIN_PASSWORD_LENGTH ->
                    "Пароль минимум $MIN_PASSWORD_LENGTH символов"
                password != confirmPassword -> "Пароли не совпадают"
                nickname.isBlank() || phone.isBlank() -> "Заполните обязательные поля"
                servers.isBlank() -> "Выберите хотя бы один сервер"
                else -> null
            }
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            sendEffect(error)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val request = RegisterUserRequest(
                login = normalizedLogin,
                password = password,
                nickname = nickname.trim(),
                phone = phone.trim(),
                vkLink = vkLink?.takeIf { it.isNotBlank() },
                discord = discord?.takeIf { it.isNotBlank() },
                servers = servers
            )

            when (val result = authRepository.registerUser(request)) {
                is Result.Success -> {
                    val body = result.data
                    if (body.success && body.user != null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                user = body.user,
                                userId = body.user.userId,
                                step = AuthStep.COMPLETE
                            )
                        }
                        sendEffect("Регистрация выполнена")
                    } else {
                        _uiState.update { it.copy(isLoading = false, error = body.message) }
                        sendEffect(body.message)
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                    sendEffect(result.message)
                }
            }
        }
    }

    private fun showRegister() {
        _uiState.update { it.copy(step = AuthStep.REGISTER, error = null) }
    }

    private fun showLogin() {
        _uiState.update { it.copy(step = AuthStep.LOGIN, error = null) }
    }

    private fun resetError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onEvent(event: AuthEvent) {
        when (event) {
            is AuthEvent.SubmitLogin -> login(event.login, event.password)
            is AuthEvent.SubmitRegistration -> register(
                login = event.login,
                password = event.password,
                confirmPassword = event.confirmPassword,
                nickname = event.nickname,
                phone = event.phone,
                vkLink = event.vkLink,
                discord = event.discord,
                servers = event.servers
            )
            AuthEvent.ShowRegister -> showRegister()
            AuthEvent.ShowLogin -> showLogin()
            AuthEvent.ResetError -> resetError()
        }
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 6
        const val MIN_LOGIN_LENGTH = 3
        private val LOGIN_REGEX = Regex("^[A-Za-z0-9_.-]+$")
    }
}

sealed interface AuthEvent {
    data class SubmitLogin(val login: String, val password: String) : AuthEvent
    data class SubmitRegistration(
        val login: String,
        val password: String,
        val confirmPassword: String,
        val nickname: String,
        val phone: String,
        val vkLink: String?,
        val discord: String?,
        val servers: String
    ) : AuthEvent
    data object ShowRegister : AuthEvent
    data object ShowLogin : AuthEvent
    data object ResetError : AuthEvent
}
