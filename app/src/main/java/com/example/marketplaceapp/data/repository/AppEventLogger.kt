package com.example.marketplaceapp.data.repository

import com.example.marketplaceapp.data.local.AppEventEntity
import com.example.marketplaceapp.data.local.EventDao

class AppEventLogger(private val eventDao: EventDao) {
    suspend fun log(
        userId: Long,
        eventType: String,
        server: String? = null,
        category: String? = null,
        payload: String? = null
    ) {
        eventDao.insert(
            AppEventEntity(
                userId = userId,
                eventType = eventType,
                server = server,
                category = category,
                payload = payload
            )
        )
    }
}
