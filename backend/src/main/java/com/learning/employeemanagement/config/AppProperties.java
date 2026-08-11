package com.learning.employeemanagement.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @ConfigurationProperties → strongly-typed binding of properties with
 *                            prefix "app" from application.properties.
 *
 * @Component               → register as a Spring bean so it can be injected.
 *
 * Compare with @Value("${app.name}"), which is field-level and string-based.
 */
@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String name;
    private String version;
    private String welcomeMessage;
}
