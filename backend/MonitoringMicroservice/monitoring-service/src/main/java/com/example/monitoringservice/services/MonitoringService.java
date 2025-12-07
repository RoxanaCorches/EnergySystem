package com.example.monitoringservice.services;

import com.example.monitoringservice.config.RabbitMQConfig;
import com.example.monitoringservice.dtos.MeasurementDTO;
import com.example.monitoringservice.entities.Device;
import com.example.monitoringservice.entities.HourlyEnergyConsumption;
import com.example.monitoringservice.repositories.DeviceRepository;
import com.example.monitoringservice.repositories.HourlyConsumptionRepository;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MonitoringService {

    private final HourlyConsumptionRepository repository;
    private final DeviceRepository deviceRepository;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public MonitoringService(
            HourlyConsumptionRepository repository,
            DeviceRepository deviceRepository,
            RabbitTemplate rabbitTemplate
    ) {
        this.repository = repository;
        this.deviceRepository = deviceRepository;
        this.rabbitTemplate = rabbitTemplate;
    }


    private void publishOverconsumption(UUID deviceId, double currentValue, double limit) {

        Map<String, Object> message = new HashMap<>();
        message.put("deviceId", deviceId.toString());
        message.put("currentValue", currentValue);
        message.put("limit", limit);
        message.put("type", "OVERCONSUMPTION");

        System.out.println("\n OVERCONSUMPTION DETECTED!");
        System.out.println("   deviceId = " + deviceId);
        System.out.println("   currentValue = " + currentValue);
        System.out.println("   limit = " + limit);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.MONITORING_WEBSOCKET,
                message
        );
    }

    @Transactional
    public void processMeasurement(MeasurementDTO measurementDTO) {

        UUID deviceId = measurementDTO.getDeviceId();
        double value = measurementDTO.getMeasurementValue();
        LocalDateTime timestamp = measurementDTO.getTimestamp();

        LocalDateTime hourStart = timestamp
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new IllegalArgumentException("Device not found: " + deviceId));

        double maxConsumption = device.getMaxConsumption();

        System.out.println("\n--- Incoming measurement ---");
        System.out.println("deviceId = " + deviceId);
        System.out.println("value = " + value);
        System.out.println("maxConsumption = " + maxConsumption);



        if (value > maxConsumption) {
            publishOverconsumption(deviceId, value, maxConsumption);
            value = maxConsumption;
        } else {
            System.out.println("OK: under max limit (" + value + "/" + maxConsumption + ")");
        }


        HourlyEnergyConsumption existing = repository
                .findByDeviceIdAndHourStart(deviceId, hourStart)
                .orElse(null);

        if (existing == null) {
            // prima măsurătoare din această oră
            HourlyEnergyConsumption hourlyEnergyConsumption = new HourlyEnergyConsumption(
                    null,
                    deviceId,
                    hourStart,
                    value
            );

            repository.save(hourlyEnergyConsumption);
        } else {

            double accumulated = existing.getTotalKwh() + value;

            if (accumulated > maxConsumption) {
                publishOverconsumption(deviceId, accumulated, maxConsumption);
                accumulated = maxConsumption;
                System.out.println("Cumulative hourly consumption capped to max: " + accumulated);
            }

            existing.setTotalKwh(accumulated);
            repository.save(existing);
        }


        System.out.printf(
                "Saved hourly: device=%s hour=%s +%.3f kWh%n",
                deviceId, hourStart, value
        );
    }


    /** -------------------------------------------------------------
     *  GET DAILY CONSUMPTIONS
     * ------------------------------------------------------------- */
    public List<HourlyEnergyConsumption> getConsumptionsForDay(
            UUID deviceId,
            LocalDateTime start,
            LocalDateTime end
    ) {
        return repository.findByDeviceIdAndHourStartBetween(deviceId, start, end);
    }
}
