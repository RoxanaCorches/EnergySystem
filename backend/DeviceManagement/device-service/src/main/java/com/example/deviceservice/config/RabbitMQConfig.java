package com.example.deviceservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE = "sync.exchange";

    //device = consumator, create, update, delete de la user micoservice
    public static final String QUEUE_USER_CREATED = "device.user.created.queue";
    public static final String DEVICE_USER_CREATED = "device.userCreated";

    public static final String QUEUE_USER_UPDATED = "device.user.updated.queue";
    public static final String DEVICE_USER_UPDATED = "device.userUpdated";

    public static final String QUEUE_USER_DELETED = "device.user.deleted.queue";
    public static final String DEVICE_USER_DELETED = "device.userDeleted";


    //device = producator, create, update, delete in monitoring microservice
    public static final String MONITORING_DEVICE_CREATED = "monitoring.deviceCreated";
    public static final String MONITORING_DEVICE_UPDATED = "monitoring.deviceUpdated";
    public static final String MONITORING_DEVICE_DELETED = "monitoring.deviceDeleted";



    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue deviceCreatedQueue() {
        return new Queue(QUEUE_USER_CREATED, true);
    }

    @Bean
    public Queue deviceUpdatedQueue() {
        return new Queue(QUEUE_USER_UPDATED, true);
    }

    @Bean
    public Queue deviceDeletedQueue() {
        return new Queue(QUEUE_USER_DELETED, true);
    }

    @Bean
    public Binding bindingCreated(Queue deviceCreatedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(deviceCreatedQueue).to(exchange).with(DEVICE_USER_CREATED);
    }

    @Bean
    public Binding bindingUpdated(Queue deviceUpdatedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(deviceUpdatedQueue).to(exchange).with(DEVICE_USER_UPDATED);
    }

    @Bean
    public Binding bindingDeleted(Queue deviceDeletedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(deviceDeletedQueue).to(exchange).with(DEVICE_USER_DELETED);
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