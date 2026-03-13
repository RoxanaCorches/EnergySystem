package com.example.devicesimulatorservice.services;

import com.example.devicesimulatorservice.entities.Measurement;
import com.example.devicesimulatorservice.config.EnergyPatternGenerator;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DeviceDataSimulatorService {
    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbitmq.exchange:sync.exchange}")
    private String exchange;

    @Value("${device.id}")
    private UUID deviceId;

    public DeviceDataSimulatorService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedRate = 10000)
    public void sendSimulatedData() {
        try {
            double consumption = EnergyPatternGenerator.generateConsumption();
            LocalDateTime timestamp = LocalDateTime.now();
            Measurement measurement = new Measurement(timestamp, deviceId, consumption);

            //datele sunt trimise spre load balancing, nu spre monitoring
            rabbitTemplate.convertAndSend("device.measurements", measurement);
            System.out.printf("Sent -> Device %s -> value: %s%n",
                    deviceId, measurement.getMeasurementValue());
        } catch (Exception e) {
            System.err.println("Error sending data: " + e.getMessage());
        }
    }
}


/*
@Service
public class DeviceDataSimulatorService {
    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbitmq.exchange:sync.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.queue:device.measurements}")
    private String queueName;

    @Value("${device.id}")
    private UUID deviceId;

    public DeviceDataSimulatorService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    //simulare pe device ul din device-service
    @Scheduled(fixedRate = 10000)
    public void sendSimulatedData() {
        try {
            double consumption = EnergyPatternGenerator.generateConsumption();
            LocalDateTime timestamp = ZonedDateTime.now(ZoneId.of("Europe/Bucharest")).toLocalDateTime();
            Measurement measurement = new Measurement(timestamp, deviceId, consumption);
            rabbitTemplate.convertAndSend(queueName, measurement);
            System.out.printf("Sent -> Device %s -> timestamp: %s, value: %s%n",
                    deviceId, measurement.getTimestamp(), measurement.getMeasurementValue());
        } catch (Exception e) {
            System.err.printf("Error sending data: %s%n", e.getMessage());
        }
    }
}
*/