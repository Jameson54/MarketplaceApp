package com.example.marketplaceapp.di

import android.content.Context
import com.example.marketplaceapp.data.SessionManager
import com.example.marketplaceapp.data.api.RetrofitClient
import com.example.marketplaceapp.data.local.MarketplaceDatabase
import com.example.marketplaceapp.data.repository.AppEventLogger
import com.example.marketplaceapp.data.repository.AuthRepository
import com.example.marketplaceapp.data.repository.ChatRepository
import com.example.marketplaceapp.data.repository.ListingRepository
import com.example.marketplaceapp.data.repository.SettingsRepository
import com.example.marketplaceapp.data.repository.UserRepository

class AppContainer(context: Context) {
    private val database = MarketplaceDatabase.get(context)
    private val api = RetrofitClient.apiService

    val sessionManager = SessionManager(context)

    private val eventLogger = AppEventLogger(database.eventDao())

    val settingsRepository = SettingsRepository(
        api, database.userDao(), database.settingsDao(), eventLogger
    )
    val userRepository = UserRepository(
        api, database.userDao(), database.listingDao(), eventLogger
    )
    val listingRepository = ListingRepository(api, database.listingDao(), eventLogger)
    val chatRepository = ChatRepository(api, database.chatDao(), eventLogger)
    val authRepository = AuthRepository(
        api, database.userDao(), settingsRepository
    )
}
