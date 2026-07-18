package com.dev.chatbot.service;

import com.dev.chatbot.dto.ChatRequest;
import com.dev.chatbot.dto.ChatResponse;

public interface ChatService {
    ChatResponse processChatMessage(ChatRequest request);
}