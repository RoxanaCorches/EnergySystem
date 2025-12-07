package com.example.devicesimulatorservice.entities;

import java.time.LocalDateTime;
import java.util.UUID;

public class Measurement {
    private LocalDateTime timestamp;
    private UUID deviceId;
    private Double measurementValue;

    public Measurement(LocalDateTime timestamp, UUID deviceId, Double measurementValue) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.measurementValue = measurementValue;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    public UUID getDeviceId() {
        return deviceId;
    }
    public void setDeviceId(UUID deviceId) {
        this.deviceId = deviceId;
    }
    public Double getMeasurementValue() {
        return measurementValue;
    }
    public void setMeasurementValue(Double measurementValue) {
        this.measurementValue = measurementValue;
    }
}
