package com.example.balancingservice;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableRabbit
public class BalancingApplication {

    public static void main(String[] args) {
        SpringApplication.run(BalancingApplication.class, args);
    }

}



