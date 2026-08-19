package com.rhotels.booking.controller;

import com.rhotels.booking.dto.ChatResponseDto;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/booking")
public class BookingAgentController {

    private final ChatClient chatClient;

    public BookingAgentController(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(new MessageChatMemoryAdvisor(chatMemory))
                .build();
    }

    @GetMapping("/chat")
    public ResponseEntity<ChatResponseDto> chat(
            @RequestParam(value = "message") String message,
            @RequestParam(value = "conversationId", required = false) String conversationId) {

        String activeConversationId = (conversationId == null || conversationId.trim().isEmpty())
                ? UUID.randomUUID().toString()
                : conversationId.trim();

        String aiResponse = this.chatClient.prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param(
                        MessageChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, 
                        activeConversationId
                ))
                .call()
                .content();

        return ResponseEntity.ok(new ChatResponseDto(activeConversationId, aiResponse));
    }
}