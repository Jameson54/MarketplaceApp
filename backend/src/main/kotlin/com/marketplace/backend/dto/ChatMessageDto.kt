package com.marketplace.backend.dto

data class ChatMessageDto(
    val id: Long? = null,
    val server: String,
    val userId: Long,
    val senderNickname: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isMine: Boolean = false,
    val isSynced: Boolean = true
)
