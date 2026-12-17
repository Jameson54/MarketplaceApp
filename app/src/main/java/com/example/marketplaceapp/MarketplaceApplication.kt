package com.example.marketplaceapp

import android.app.Application
import com.example.marketplaceapp.di.AppContainer

class MarketplaceApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
