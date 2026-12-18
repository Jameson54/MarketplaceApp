package com.example.marketplaceapp.di

import android.content.Context
import com.example.marketplaceapp.data.SessionManager
import com.example.marketplaceapp.data.api.RetrofitClient
import com.example.marketplaceapp.data.local.MarketplaceDatabase
import com.example.marketplaceapp.data.repository.AppEventLogger
import com.example.marketplaceapp.data.repository.AuthRepository
import com.example.marketplaceapp.data.repository.ChatRepository
import com.example.marketplaceapp.data.repository.ListingRepository
import com.example.marketplaceapp.data.repository.SessionRepository
import com.example.marketplaceapp.data.repository.SettingsRepository
import com.example.marketplaceapp.data.repository.UserRepository
import com.example.marketplaceapp.util.MediaFileHelper

class AppContainer(context: Context) {
    private val database = MarketplaceDatabase.get(context)
    private val api = RetrofitClient.apiService
    private val sessionManager = SessionManager(context)
    private val eventLogger = AppEventLogger(database.eventDao())

    val mediaFileHelper = MediaFileHelper(context)
    val sessionRepository = SessionRepository(sessionManager)

    val settingsRepository = SettingsRepository(
        api = api,
        userDao = database.userDao(),
        settingsDao = database.settingsDao(),
        eventLogger = eventLogger
    )
    val userRepository = UserRepository(
        api = api,
        userDao = database.userDao(),
        listingDao = database.listingDao(),
        cacheMetaDao = database.cacheMetaDao(),
        eventLogger = eventLogger,
        mediaFileHelper = mediaFileHelper
    )
    val listingRepository = ListingRepository(
        api = api,
        listingDao = database.listingDao(),
        cacheMetaDao = database.cacheMetaDao(),
        eventLogger = eventLogger,
        mediaFileHelper = mediaFileHelper
    )
    val chatRepository = ChatRepository(
        api = api,
        chatDao = database.chatDao(),
        eventLogger = eventLogger
    )
    val authRepository = AuthRepository(
        api = api,
        userDao = database.userDao(),
        settingsRepository = settingsRepository
    )
}
