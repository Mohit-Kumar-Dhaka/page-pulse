package com.pagepulse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * Main entry point for the Page Pulse Spring Boot application.
 * Enables MongoDB auditing for automatic timestamp management.
 */
@SpringBootApplication
@EnableMongoAuditing
public class PagePulseApplication {

    public static void main(String[] args) {
        SpringApplication.run(PagePulseApplication.class, args);
    }
}
