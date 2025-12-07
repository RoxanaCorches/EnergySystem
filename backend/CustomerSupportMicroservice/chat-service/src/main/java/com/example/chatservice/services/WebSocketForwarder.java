package com.example.chatservice.services;

import com.example.chatservice.config.RabbitMQConfig;
import com.example.chatservice.entities.ChatMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketForwarder {
    private final RabbitTemplate rabbitTemplate;
    public WebSocketForwarder(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // trimit mesaj catre bot
    public void send(ChatMessage message) {
        System.out.println("Sending message: " + message);
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.CHAT_ROUTING_KEY,
                message
        );
    }

    // trimit masaj catre admin
    public void sendClientToAdmin(ChatMessage message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.CLIENT_TO_ADMIN_ROUTING,
                message
        );
    }

    // trimit mesaj catre client
    public void sendAdminToClient(ChatMessage message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ADMIN_TO_CLIENT_ROUTING,
                message
        );
    }
}