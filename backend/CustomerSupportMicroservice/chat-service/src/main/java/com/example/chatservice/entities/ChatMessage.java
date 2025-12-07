package com.example.chatservice.entities;

import java.util.UUID;

public class ChatMessage {
    private UUID userId;
    private String message;

    public ChatMessage() {}

    public ChatMessage(UUID userId, String message) {
        this.userId = userId;
        this.message = message;
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}