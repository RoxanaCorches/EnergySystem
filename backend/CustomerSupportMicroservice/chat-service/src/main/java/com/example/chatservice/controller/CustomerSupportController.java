package com.example.chatservice.controller;

import com.example.chatservice.entities.ChatMessage;
import com.example.chatservice.services.AIDrivenService;
import com.example.chatservice.services.RuleBasedService;
import com.example.chatservice.services.WebSocketForwarder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/support")
public class CustomerSupportController {

    private final RuleBasedService ruleService;
    private final AIDrivenService aiService;
    private final WebSocketForwarder forwarder;

    public CustomerSupportController(RuleBasedService ruleService, AIDrivenService aiService,  WebSocketForwarder forwarder) {
        this.ruleService = ruleService;
        this.aiService = aiService;
        this.forwarder = forwarder;
    }

    @PostMapping("/chat")
    public ChatMessage handleChat(@RequestBody ChatMessage chatMessage) {
        String botReply = ruleService.matchRule(chatMessage.getMessage());
        if (botReply != null) {
            ChatMessage response = new ChatMessage(chatMessage.getUserId(), botReply);
            forwarder.send(response);
            return response;
        }
        String aiReply = aiService.askAi(chatMessage.getMessage());
        ChatMessage response = new ChatMessage(chatMessage.getUserId(), aiReply);
        forwarder.send(response);
        return response;
    }

    @PostMapping("/chat/admin")
    public ChatMessage handleAdminChat(@RequestBody ChatMessage chatMessage) {
        forwarder.sendClientToAdmin(chatMessage);
        return new ChatMessage(
                chatMessage.getUserId(),
                "Mesaj trimis către un administrator."
        );
    }

    @PostMapping("/chat/admin/reply")
    public void adminReply(@RequestBody ChatMessage msg) {
        forwarder.sendAdminToClient(msg);
    }
}