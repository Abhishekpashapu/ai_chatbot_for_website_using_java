package com.dev.chatbot.repository;

import com.dev.chatbot.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    // Custom query fetch method to retrieve message history sequentially for a session
    List<ChatMessage> findByChatSessionIdOrderByTimestampAsc(String sessionId);
}