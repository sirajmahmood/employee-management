package com.learning.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API Gateway — single entry point for all clients.
 *
 *   Angular (:4200) ──► Gateway (:8081) ──► Backend (:8080)
 *
 * Responsibilities:
 *   - Routing            (application.yml)
 *   - CORS               (centralized here; removed from backend controllers)
 *   - Rate limiting      (RateLimitFilter — in-memory token bucket)
 *   - Correlation IDs    (CorrelationIdFilter — X-Request-Id + access log)
 */
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
