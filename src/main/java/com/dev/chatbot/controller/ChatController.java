package com.dev.chatbot.controller;

import com.dev.chatbot.dto.ChatRequest;
import com.dev.chatbot.dto.ChatResponse;
import com.dev.chatbot.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse sendMessage(@Valid @RequestBody ChatRequest request) {
        return chatService.processChatMessage(request);
    }
}