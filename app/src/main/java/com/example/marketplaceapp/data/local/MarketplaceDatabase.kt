package com.example.marketplaceapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ListingEntity::class,
        ChatMessageEntity::class,
        AppSettingEntity::class,
        AppEventEntity::class,
        CacheMetaEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MarketplaceDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun listingDao(): ListingDao
    abstract fun chatDao(): ChatDao
    abstract fun settingsDao(): SettingsDao
    abstract fun eventDao(): EventDao
    abstract fun cacheMetaDao(): CacheMetaDao

    companion object {
        @Volatile
        private var INSTANCE: MarketplaceDatabase? = null

        fun get(context: Context): MarketplaceDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MarketplaceDatabase::class.java,
                    "marketplace.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
