package com.example.monitoringservice.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public class HourlyEnergyConsumptionDTO {
    private UUID id;
    private UUID deviceId;
    private LocalDateTime hourStart;
    private double total;

    public HourlyEnergyConsumptionDTO() {}

    public HourlyEnergyConsumptionDTO(UUID id, UUID deviceId, LocalDateTime hourStart, double total) {
        this.id = id;
        this.deviceId = deviceId;
        this.hourStart = hourStart;
        this.total = total;
    }

    public UUID getId() {
        return id;
    }

    public UUID getDeviceId() {
        return deviceId;
    }

    public LocalDateTime getHourStart() {
        return hourStart;
    }

    public double getTotal() {
        return total;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setDeviceId(UUID deviceId) {
        this.deviceId = deviceId;
    }

    public void setHourStart(LocalDateTime hourStart) {
        this.hourStart = hourStart;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}
