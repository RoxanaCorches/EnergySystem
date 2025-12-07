package com.example.auth.config;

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
    public static final String EXCHANGE = "sync.exchange";

    //auth = producator, trimite catre user microservice
    public static final String USER_AUTH_CREATED = "user.authCreated";

    //auth = consumator, update si delete de la User
    public static final String QUEUE_USER_AUTH_UPDATED = "auth.user.updated.queue";
    public static final String AUTH_USER_UPDATED = "auth.userUpdated";

    public static final String QUEUE_USER_AUTH_DELETED  = "auth.user.deleted.queue";
    public static final String AUTH_USER_DELETED = "auth.userDeleted";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue authUpdatedQueue() {
        return new Queue(QUEUE_USER_AUTH_UPDATED, true);
    }

    @Bean
    public Queue authDeletedQueue() {
        return new Queue(QUEUE_USER_AUTH_DELETED, true);
    }

    @Bean
    public Binding bindingUpdatedAuth(Queue authUpdatedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(authUpdatedQueue).to(exchange).with(AUTH_USER_UPDATED);
    }

    @Bean
    public Binding bindingDeletedAuth(Queue authDeletedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(authDeletedQueue).to(exchange).with(AUTH_USER_DELETED);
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