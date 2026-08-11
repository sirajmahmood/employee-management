package com.learning.employeemanagement.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @Configuration → marks this as a Java-based config class (a source of beans).
 *
 * CORS is now handled centrally by the API gateway (gateway module,
 * application.yml → spring.cloud.gateway.globalcors). Browsers talk to the
 * gateway (:8081), so the backend (:8080) no longer needs CORS mappings.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
}
