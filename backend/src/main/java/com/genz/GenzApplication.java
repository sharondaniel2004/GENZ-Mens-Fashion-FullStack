package com.genz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the GENZ Men's Fashion & Custom Stitching Spring Boot API.
 * Starts the embedded Tomcat server, scans com.genz components, and runs Flyway migrations.
 */
@SpringBootApplication
public class GenzApplication {
    public static void main(String[] args) {
        SpringApplication.run(GenzApplication.class, args);
    }
}
