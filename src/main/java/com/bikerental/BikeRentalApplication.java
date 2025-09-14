package com.bikerental;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Spring Boot application class for the Bike Rental System.
 * 
 * This application provides a comprehensive bike rental platform with:
 * - User registration and verification
 * - Bike inventory management
 * - Booking and payment processing
 * - Real-time tracking
 * - Admin dashboard
 * - Fleet management
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class BikeRentalApplication {

    public static void main(String[] args) {
        SpringApplication.run(BikeRentalApplication.class, args);
    }
}
