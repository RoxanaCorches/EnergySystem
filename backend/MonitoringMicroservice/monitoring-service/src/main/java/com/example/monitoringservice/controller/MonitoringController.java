package com.example.monitoringservice.controller;

import com.example.monitoringservice.dtos.HourlyEnergyConsumptionDTO;
import com.example.monitoringservice.services.MonitoringService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/monitoring")
public class MonitoringController {
    public final MonitoringService monitoringService;
    public MonitoringController(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @GetMapping("/{deviceId}/day")
    public List<HourlyEnergyConsumptionDTO> getDailyConsumptions(
            @PathVariable UUID deviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {

        LocalDateTime startOfDay =date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        return monitoringService.getConsumptionsForDay(deviceId, startOfDay, endOfDay)
                .stream()
                .map(e -> new HourlyEnergyConsumptionDTO(
                        e.getId(),
                        e.getDeviceId(),
                        e.getHourStart(),
                        e.getTotalKwh()
                ))
                .toList();
    }
}

