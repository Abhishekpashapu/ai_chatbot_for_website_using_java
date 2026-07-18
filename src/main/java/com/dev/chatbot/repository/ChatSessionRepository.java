package com.dev.chatbot.repository;

import com.dev.chatbot.model.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, String> {
    // Basic CRUD utilities are inherited automatically
}