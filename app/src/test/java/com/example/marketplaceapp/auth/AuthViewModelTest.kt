package com.example.marketplaceapp.auth

import com.example.marketplaceapp.data.api.ApiService
import com.example.marketplaceapp.data.local.AppEventEntity
import com.example.marketplaceapp.data.local.AppSettingEntity
import com.example.marketplaceapp.data.local.EventDao
import com.example.marketplaceapp.data.local.SettingsDao
import com.example.marketplaceapp.data.local.UserDao
import com.example.marketplaceapp.data.local.UserEntity
import com.example.marketplaceapp.data.model.*
import com.example.marketplaceapp.data.repository.AppEventLogger
import com.example.marketplaceapp.data.repository.AuthRepository
import com.example.marketplaceapp.data.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MultipartBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun shortLoginSetsValidationErrorWithoutNetworkCall() = runTest {
        val viewModel = AuthViewModel(createAuthRepository(loginSuccess = true))

        viewModel.onEvent(AuthEvent.SubmitLogin("ab", "123456"))

        assertNotNull(viewModel.uiState.value.error)
        assertEquals(AuthStep.LOGIN, viewModel.uiState.value.step)
    }

    @Test
    fun validLoginTransitionsToCompleteAndDoesNotLockPasswordChange() = runTest {
        val userDao = InMemoryUserDao()
        val settingsDao = InMemorySettingsDao()
        val settingsRepo = SettingsRepository(
            api = AuthFakeApi(loginSuccess = true),
            userDao = userDao,
            settingsDao = settingsDao,
            eventLogger = AppEventLogger(NoOpEventDao())
        )
        val authRepo = AuthRepository(AuthFakeApi(loginSuccess = true), userDao, settingsRepo)
        val viewModel = AuthViewModel(authRepo)

        viewModel.onEvent(AuthEvent.SubmitLogin("ivan_2026", "secret123"))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(AuthStep.COMPLETE, state.step)
        assertEquals(42L, state.userId)
        assertNull(state.error)
        // Новый пользователь с lastPasswordChange == null может сразу сменить пароль
        assertEquals(true, settingsRepo.canChangePassword(42L))
    }

    private fun createAuthRepository(loginSuccess: Boolean): AuthRepository {
        val userDao = InMemoryUserDao()
        val settingsDao = InMemorySettingsDao()
        val api = AuthFakeApi(loginSuccess)
        val settingsRepo = SettingsRepository(api, userDao, settingsDao, AppEventLogger(NoOpEventDao()))
        return AuthRepository(api, userDao, settingsRepo)
    }
}

private class InMemoryUserDao : UserDao {
    private val users = MutableStateFlow<Map<Long, UserEntity>>(emptyMap())
    override fun observeUser(userId: Long): Flow<UserEntity?> = users.map { it[userId] }
    override suspend fun getUser(userId: Long): UserEntity? = users.value[userId]
    override suspend fun getUserByLogin(login: String): UserEntity? =
        users.value.values.firstOrNull { it.login == login }
    override suspend fun upsert(user: UserEntity) {
        users.value = users.value + (user.userId to user)
    }
    override suspend fun updatePassword(userId: Long, hash: String, changedAt: Long, isSynced: Boolean) {
        val existing = users.value[userId] ?: return
        upsert(existing.copy(passwordHash = hash, passwordChangedAt = changedAt, isSynced = isSynced))
    }
    override suspend fun getPasswordHash(userId: Long): String? = users.value[userId]?.passwordHash
    override suspend fun getPasswordHashByLogin(login: String): String? = getUserByLogin(login)?.passwordHash
}

private class InMemorySettingsDao : SettingsDao {
    private val values = MutableStateFlow<Map<String, String>>(emptyMap())
    override suspend fun getValue(key: String): String? = values.value[key]
    override fun observeValue(key: String): Flow<String?> = values.map { it[key] }
    override suspend fun setValue(setting: AppSettingEntity) {
        values.value = values.value + (setting.key to setting.value)
    }
}

private class NoOpEventDao : EventDao {
    override suspend fun insert(event: AppEventEntity) = Unit
    override fun observeEvents(userId: Long): Flow<List<AppEventEntity>> = MutableStateFlow(emptyList())
    override suspend fun getRecent(limit: Int): List<AppEventEntity> = emptyList()
}

private class AuthFakeApi(private val loginSuccess: Boolean) : ApiService {
    override suspend fun login(request: LoginRequest): Response<AuthResponse> {
        return if (loginSuccess) {
            Response.success(
                AuthResponse(
                    success = true,
                    message = "Вход выполнен",
                    user = UserDto(
                        userId = 42L,
                        login = request.login,
                        nickname = "Ivan",
                        phone = "555-1234",
                        vkLink = null,
                        discord = null,
                        servers = "01,02",
                        registrationDate = "2026-12-18T12:00:00",
                        lastPasswordChange = null
                    )
                )
            )
        } else {
            Response.success(AuthResponse(false, "Неверный логин или пароль", null))
        }
    }

    override suspend fun register(request: RegisterUserRequest): Response<AuthResponse> = TODO()
    override suspend fun changePassword(userId: Long, request: ChangePasswordRequest): Response<AuthResponse> = TODO()
    override suspend fun getUser(userId: Long): Response<UserDto> = TODO()
    override suspend fun updateUser(userId: Long, request: UpdateUserRequest): Response<UserDto> = TODO()
    override suspend fun uploadAvatar(userId: Long, file: MultipartBody.Part): Response<UserDto> = TODO()
    override suspend fun uploadMedia(file: MultipartBody.Part): Response<MediaUploadResponse> = TODO()
    override suspend fun createListing(request: CreateListingRequest): Response<ListingDto> = TODO()
    override suspend fun getUserListings(userId: Long): Response<List<ListingDto>> = TODO()
    override suspend fun getServerListings(server: String, category: String): Response<List<ListingDto>> = TODO()
    override suspend fun recordListingView(id: Long, userId: Long): Response<Map<String, Long>> = TODO()
    override suspend fun deleteListing(id: Long): Response<Void> = TODO()
    override suspend fun getChatMessages(server: String, userId: Long?): Response<List<ChatMessageDto>> = TODO()
    override suspend fun sendChatMessage(request: ChatMessageDto): Response<ChatMessageDto> = TODO()
}
