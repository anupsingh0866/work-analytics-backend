package com.workanalytics.backend.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Binds from application.yml:
 * app:
 *   security:
 *     cors:
 *       allowed-origins: "http://localhost:5173,http://localhost:3000"
 *       allowed-methods: "GET,POST,PUT,DELETE,OPTIONS,PATCH"
 *       allowed-headers: "*"
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.security.cors")
public class CorsProps {
    private String allowedOrigins = "http://localhost:5173,http://localhost:3000";
    private String allowedMethods = "GET,POST,PUT,DELETE,OPTIONS,PATCH";
    private String allowedHeaders = "*";
}
