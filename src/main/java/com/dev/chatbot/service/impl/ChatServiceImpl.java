package com.dev.chatbot.service.impl;

import com.dev.chatbot.dto.ChatRequest;
import com.dev.chatbot.dto.ChatResponse;
import com.dev.chatbot.model.ChatMessage;
import com.dev.chatbot.model.ChatSession;
import com.dev.chatbot.repository.ChatMessageRepository;
import com.dev.chatbot.repository.ChatSessionRepository;
import com.dev.chatbot.service.ChatService;
import com.dev.chatbot.service.ai.AiClientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatServiceImpl implements ChatService {

    private static final Logger logger = LoggerFactory.getLogger(ChatServiceImpl.class);

    private final AiClientService aiClientService;
    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;

    // Inject our data access layer beans via constructor injection
    public ChatServiceImpl(AiClientService aiClientService,
                           ChatSessionRepository sessionRepository,
                           ChatMessageRepository messageRepository) {
        this.aiClientService = aiClientService;
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
    }

    @Override
    @Transactional // Ensures database operations roll back cleanly if an error occurs
    public ChatResponse processChatMessage(ChatRequest request) {
        logger.info("Handling message storage pipeline...");

        // For temporary simplicity, we create a default fallback session if none exists
        // In the next phase, the client will pass a persistent session ID
        String defaultSessionId = "default-active-session";
        ChatSession session = sessionRepository.findById(defaultSessionId)
                .orElseGet(() -> {
                    ChatSession newSession = new ChatSession();
                    newSession.setId(defaultSessionId);
                    return sessionRepository.save(newSession);
                });

        // 1. Persist User message record
        ChatMessage userMessage = new ChatMessage(session, "USER", request.getMessage());
        messageRepository.save(userMessage);

        // 2. Query AI client strategy engine
        String aiResponseText = aiClientService.generateAiResponse(request.getMessage());

        // 3. Persist AI response record
        ChatMessage aiMessage = new ChatMessage(session, "AI", aiResponseText);
        messageRepository.save(aiMessage);

        return new ChatResponse(aiResponseText);
    }
}