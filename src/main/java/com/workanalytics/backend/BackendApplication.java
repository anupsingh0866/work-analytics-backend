package com.workanalytics.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * WorkAnalytics Backend
 *
 * Entry point for the Spring Boot application.
 *
 * Package structure:
 *   com.workanalytics.backend
 *   ├── config/         SecurityConfig, CorsProps
 *   ├── security/       JwtUtil, JwtAuthFilter, SecurityUtil, UserDetailsServiceImpl
 *   ├── exception/      GlobalExceptionHandler + custom exceptions
 *   ├── enums/          11 enum types
 *   ├── entity/         18 JPA entities
 *   ├── repository/     18 Spring Data repositories
 *   ├── dto/            Request + response DTOs (9 feature packages)
 *   ├── controller/     10 REST controllers
 *   └── service/        11 interfaces + 11 implementations
 */
@SpringBootApplication
@EnableScheduling   // needed for future scheduled jobs (performance snapshots, token cleanup)
@EnableConfigurationProperties
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}
}