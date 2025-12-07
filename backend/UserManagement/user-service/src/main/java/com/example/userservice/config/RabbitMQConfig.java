package com.example.userservice.config;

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

    //user = consumator, pt creare user de la auth
    public static final String AUTH_USER_QUEUE = "user.auth.created.queue";
    public static final String USER_AUTH_CREATED = "user.authCreated";

    //user = producator, se creaza user in device microservice, update si delete
    public static final String DEVICE_USER_CREATED = "device.userCreated";
    public static final String DEVICE_USER_UPDATED = "device.userUpdated";
    public static final String DEVICE_USER_DELETED = "device.userDeleted";

    //user = producator, se face update si delete in auth microservice
    public static final String AUTH_USER_UPDATED = "auth.userUpdated";
    public static final String AUTH_USER_DELETED = "auth.userDeleted";


    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue userCreatedQueue() {
        return new Queue(AUTH_USER_QUEUE, true);
   }

    @Bean
    public Binding bindingCreatedUser(Queue userCreatedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(userCreatedQueue).to(exchange).with(USER_AUTH_CREATED);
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
