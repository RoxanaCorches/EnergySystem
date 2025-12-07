package com.example.monitoringservice.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "monitorings")
public class Monitoring {

    @Id
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @JdbcTypeCode(SqlTypes.UUID)
    @Column(name = "device_id", nullable = false)
    private UUID deviceId;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(name = "measurement_value", nullable = false)
    private double measurementValue;

    public Monitoring() {}

    public Monitoring(UUID id, UUID deviceId, Instant timestamp, double measurementValue) {
        this.id = id;
        this.deviceId = deviceId;
        this.timestamp = timestamp;
        this.measurementValue = measurementValue;
    }

    public UUID getId() { return id; }
    public UUID getDeviceId() { return deviceId; }
    public Instant getTimestamp() { return timestamp; }
    public double getMeasurementValue() { return measurementValue; }

    public void setId(UUID id) { this.id = id; }
    public void setDeviceId(UUID deviceId) { this.deviceId = deviceId; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public void setMeasurementValue(double measurementValue) { this.measurementValue = measurementValue; }
}
