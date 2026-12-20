package com.marketplace.backend.controller

import com.marketplace.backend.dto.ChatMessageDto
import com.marketplace.backend.entity.ChatMessage
import com.marketplace.backend.repository.ChatMessageRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/chat")
class ChatController(
    private val chatMessageRepository: ChatMessageRepository
) {

    @GetMapping("/messages")
    fun getMessages(
        @RequestParam server: String,
        @RequestParam(required = false) userId: Long?
    ): List<ChatMessageDto> {
        return chatMessageRepository.findByServerOrderByTimestampAscIdAsc(server).map { entity ->
            ChatMessageDto(
                id = entity.id,
                server = entity.server,
                userId = entity.userId,
                senderNickname = entity.senderNickname,
                text = entity.text,
                timestamp = entity.timestamp,
                isMine = userId != null && userId == entity.userId,
                isSynced = true
            )
        }
    }

    @PostMapping("/messages")
    fun sendMessage(@RequestBody message: ChatMessageDto): ChatMessageDto {
        val timestamp = message.timestamp.takeIf { it > 0 } ?: System.currentTimeMillis()
        val saved = chatMessageRepository.save(
            ChatMessage(
                server = message.server,
                userId = message.userId,
                senderNickname = message.senderNickname,
                text = message.text,
                timestamp = timestamp
            )
        )
        return ChatMessageDto(
            id = saved.id,
            server = saved.server,
            userId = saved.userId,
            senderNickname = saved.senderNickname,
            text = saved.text,
            timestamp = saved.timestamp,
            isMine = true,
            isSynced = true
        )
    }
}
