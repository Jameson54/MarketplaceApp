package com.marketplace.backend.controller

import com.marketplace.backend.dto.ChatMessageDto
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@RestController
@RequestMapping("/api/chat")
class ChatController {

    private val messages = ConcurrentHashMap<String, MutableList<ChatMessageDto>>()
    private val nextId = AtomicLong(1_000_000_000L)

    @GetMapping("/messages")
    fun getMessages(
        @RequestParam server: String,
        @RequestParam(required = false) userId: Long?
    ): List<ChatMessageDto> {
        val stored = messages[server].orEmpty()
        return synchronized(stored) {
            stored.map { it.copy(isMine = userId != null && userId == it.userId) }
        }
    }

    @PostMapping("/messages")
    fun sendMessage(@RequestBody message: ChatMessageDto): ChatMessageDto {
        val timestamp = message.timestamp.takeIf { it > 0 } ?: System.currentTimeMillis()
        val stored = messages.getOrPut(message.server) { mutableListOf() }
        val saved = message.copy(
            id = nextId.incrementAndGet(),
            timestamp = timestamp,
            isMine = true,
            isSynced = true
        )
        synchronized(stored) { stored.add(saved) }
        return saved
    }
}
