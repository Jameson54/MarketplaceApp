package com.marketplace.backend.entity

import jakarta.persistence.*

@Entity
@Table(name = "chat_messages")
class ChatMessage(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "server", nullable = false, length = 10)
    var server: String = "",

    @Column(name = "user_id", nullable = false)
    var userId: Long = 0,

    @Column(name = "sender_nickname", nullable = false, length = 100)
    var senderNickname: String = "",

    @Column(name = "text", nullable = false, columnDefinition = "TEXT")
    var text: String = "",

    @Column(name = "timestamp", nullable = false)
    var timestamp: Long = System.currentTimeMillis()
)
