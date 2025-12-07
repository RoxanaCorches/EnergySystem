package com.example.deviceservice.dtos;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class DeviceDTO implements Serializable {
    private UUID id;
    private String name;
    private Double maxConsumption;
    private String description;


    public DeviceDTO() {}

    public DeviceDTO(UUID id, String name, Double maxConsumption, String description) {
        this.id = id;
        this.name = name;
        this.maxConsumption = maxConsumption;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Double getMaxConsumption() {
        return maxConsumption;
    }

    public String getDescription() {
        return description;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setMaxConsumption(Double maxConsumption) {
        this.maxConsumption = maxConsumption;
    }
}
