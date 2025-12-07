package com.example.monitoringservice.repositories;

import com.example.monitoringservice.entities.HourlyEnergyConsumption;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HourlyConsumptionRepository extends JpaRepository<HourlyEnergyConsumption, UUID> {
    Optional<HourlyEnergyConsumption> findByDeviceIdAndHourStart(UUID deviceId, LocalDateTime hourStart);
    List<HourlyEnergyConsumption> findByDeviceIdAndHourStartBetween(UUID deviceId, LocalDateTime startOfDay, LocalDateTime endOfDay);
}
