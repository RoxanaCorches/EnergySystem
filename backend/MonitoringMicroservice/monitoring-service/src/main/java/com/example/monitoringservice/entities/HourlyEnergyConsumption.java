package com.example.monitoringservice.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "hourly_consumption", uniqueConstraints = @UniqueConstraint(columnNames = {"device_id", "hour_start"}))
public class HourlyEnergyConsumption {
    @Id
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "device_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID deviceId;

    @Column(name = "hour_start", nullable = false)
    private LocalDateTime hourStart;

    @Column(name = "total", nullable = false)
    private double total;

    public HourlyEnergyConsumption() {}

    public HourlyEnergyConsumption(UUID id, UUID deviceId, LocalDateTime hourStart, double total) {
        this.id = id;
        this.deviceId = deviceId;
        this.hourStart = hourStart;
        this.total = total;
    }

    public UUID getId() { return id; }

    public UUID getDeviceId() { return deviceId; }

    public LocalDateTime getHourStart() { return hourStart; }

    public double getTotalKwh() { return total; }

    public void setId(UUID id) { this.id = id; }

    public void setDeviceId(UUID deviceId) { this.deviceId = deviceId; }

    public void setHourStart(LocalDateTime hourStart) { this.hourStart = hourStart; }

    public void setTotalKwh(double totalKwh) { this.total = totalKwh; }
}
