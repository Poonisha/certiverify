package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
    "com.example.demo",
    "soa"
})
@EnableJpaRepositories(basePackages = "soa.repo")
@EntityScan(basePackages = "soa.model")
public class VertificationServiceApplication {


    public static void main(String[] args) {
        SpringApplication.run(
            VertificationServiceApplication.class, args);
    }
}