package com.marketplace.backend.repository

import com.marketplace.backend.entity.ChatMessage
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ChatMessageRepository : JpaRepository<ChatMessage, Long> {
    fun findByServerOrderByTimestampAscIdAsc(server: String): List<ChatMessage>
}
