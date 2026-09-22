package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.*;

@SpringBootApplication(scanBasePackages = {"com.example.demo", "soa"})

@EnableJpaRepositories(basePackages = "soa.repo")

@EntityScan(basePackages = "soa.Auth_service.entity")

public class AuthServiceApplication {

    public static void main(String[] args) {

        SpringApplication.run(AuthServiceApplication.class, args);

    }
}