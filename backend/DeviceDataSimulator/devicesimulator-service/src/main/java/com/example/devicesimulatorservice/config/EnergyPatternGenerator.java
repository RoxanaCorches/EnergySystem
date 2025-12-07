package com.example.devicesimulatorservice.config;

import java.time.LocalTime;
import java.util.Random;

public class EnergyPatternGenerator {
        private static final Random random = new Random();
        public static double generateConsumption() {
            LocalTime now = LocalTime.now();
            double baseConsumption;

            if (now.isAfter(LocalTime.of(0, 0)) && now.isBefore(LocalTime.of(7, 0))) {
                baseConsumption = 0.1 + random.nextDouble() * 0.1;
            } else if (now.isBefore(LocalTime.of(12, 0))) {
                baseConsumption = 0.3 + random.nextDouble() * 0.3;
            } else if (now.isBefore(LocalTime.of(18, 0))) {
                baseConsumption = 0.4 + random.nextDouble() * 0.4;
            } else if (now.isBefore(LocalTime.of(23, 0))) {
                baseConsumption = 0.7 + random.nextDouble() * 0.3;
            } else {
                baseConsumption = 0.2 + random.nextDouble() * 0.2;
            }

            double variation = 1 + (random.nextDouble() - 0.5) / 10;
            return Math.round(baseConsumption * variation * 1000.0) / 1000.0;
        }
    }
