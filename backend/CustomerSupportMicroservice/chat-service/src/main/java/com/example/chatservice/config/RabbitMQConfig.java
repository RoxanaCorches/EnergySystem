package com.example.chatservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    // producator pt chat
    public static final String EXCHANGE = "sync.exchange";
    public static final String CHAT_ROUTING_KEY = "chat.message";

    //producator, pt comunicare client, admin si invers
    //public static final String CLIENT_TO_ADMIN_QUEUE = "client.to.admin.queue";
    //public static final String ADMIN_TO_CLIENT_QUEUE = "admin.to.client.queue";

    public static final String CLIENT_TO_ADMIN_ROUTING = "chat.client.to.admin";
    public static final String ADMIN_TO_CLIENT_ROUTING = "chat.admin.to.client";


    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);
        return rabbitTemplate;
    }
}
