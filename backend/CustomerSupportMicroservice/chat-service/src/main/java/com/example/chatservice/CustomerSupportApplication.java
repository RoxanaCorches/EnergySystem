package com.example.chatservice;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableRabbit
public class CustomerSupportApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerSupportApplication.class, args);
    }

}



