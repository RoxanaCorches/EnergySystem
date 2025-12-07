package com.example.monitoringservice.services;

import com.example.monitoringservice.config.RabbitMQConfig;
import com.example.monitoringservice.dtos.MeasurementDTO;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MeasurementConsumer {
    private final MonitoringService monitoringService;

    public MeasurementConsumer(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    /*
    @RabbitListener(queues = RabbitMQConfig.DEVICE_MONITORING_QUEUE)
    public void receive(MeasurementDTO measurement) {
        try {
            monitoringService.processMeasurement(measurement);
        } catch (Exception e) {
            System.err.println("Error processing message: " + e.getMessage());
        }
    }
     */

    @Value("${INSTANCE_ID}")
    private int instanceId;

    @RabbitListener(queues = "ingest.queue.${INSTANCE_ID}")
    public void receiveMeasurement(MeasurementDTO msg) {
        monitoringService.processMeasurement(msg);
    }

}