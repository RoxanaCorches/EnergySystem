package com.example.devicesimulatorservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DeviceSimulatorApplication {
    public static void main(String[] args) {
        SpringApplication.run(com.example.devicesimulatorservice.DeviceSimulatorApplication.class, args);
    }
}



