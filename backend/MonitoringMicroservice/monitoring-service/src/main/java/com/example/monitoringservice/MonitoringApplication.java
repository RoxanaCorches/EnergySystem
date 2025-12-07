package com.example.monitoringservice;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableRabbit
public class MonitoringApplication {

    public static void main(String[] args) {
        SpringApplication.run(com.example.monitoringservice.MonitoringApplication.class, args);
    }

}



