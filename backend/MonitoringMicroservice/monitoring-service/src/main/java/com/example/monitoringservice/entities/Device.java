package com.example.monitoringservice.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "devices")
public class Device implements Serializable {
    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(name = "max_consumption", nullable = false)
    private Double maxConsumption;

    @Column(nullable = false)
    private String description;

    public Device() {}

    public Device(UUID id, String name, Double maxConsumption, String description) {
        this.id = id;
        this.name = name;
        this.maxConsumption = maxConsumption;
        this.description = description;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public Double getMaxConsumption() { return maxConsumption; }
    public String getDescription() { return description; }

    public void setId(UUID id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setMaxConsumption(Double maxConsumption) { this.maxConsumption = maxConsumption; }
    public void setDescription(String description) { this.description = description; }
}
