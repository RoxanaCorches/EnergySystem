package com.example.balancingservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE = "sync.exchange";

    //consumator, de la simulator
    public static final String DEVICE_BALANCING_QUEUE = "device.measurements";

    // prefix UNIC pentru cozi de ingestie
    public static final String INGEST_QUEUE_PREFIX = "ingest.queue.";

    @Value("${LB_REPLICAS}")
    private int replicas;

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue deviceBalancingQueue() {
        return new Queue(DEVICE_BALANCING_QUEUE , true);
    }

    @Bean
    public Declarables ingestionQueues() {
        List<Declarable> list = new ArrayList<>();

        for (int i = 1; i <= replicas; i++) {
            String queueName = INGEST_QUEUE_PREFIX + i;
            String routingKey = "ingest." + i;             

            Queue queue = new Queue(queueName, true);
            Binding binding = BindingBuilder.bind(queue)
                    .to(exchange())
                    .with(routingKey);

            list.add(queue);
            list.add(binding);
        }

        return new Declarables(list);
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
