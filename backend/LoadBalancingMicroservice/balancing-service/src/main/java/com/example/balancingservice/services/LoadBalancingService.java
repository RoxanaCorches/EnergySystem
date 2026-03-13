package com.example.balancingservice.services;

import com.example.balancingservice.config.RabbitMQConfig;
import com.example.balancingservice.entities.Measurement;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LoadBalancingService {
    private final RabbitTemplate rabbitTemplate;

    @Value("${LB_REPLICAS}")
    private int replicas;

    private int k = 0;

    public LoadBalancingService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitMQConfig.DEVICE_BALANCING_QUEUE)
    public void distribute(Measurement measurement) {
        // consistent hashing
        //int bucket = Math.abs(measurement.getDeviceId().hashCode()) % replicas + 1;
        int bucket = k % replicas + 1;
        k++;

        String routingKey = "ingest." + bucket;
        System.out.println(
                "LB -> device " + measurement.getDeviceId() +
                        " -> replica " + bucket + " (" + routingKey + ")"
        );
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                routingKey,
                measurement
        );
    }
}
