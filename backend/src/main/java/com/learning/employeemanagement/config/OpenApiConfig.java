package com.learning.employeemanagement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3.x specification metadata (springdoc).
 *
 * Generated spec:  /api/v3/api-docs   (JSON)  |  /api/v3/api-docs.yaml
 * Swagger UI:      /api/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI employeeManagementOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Employee Management API")
                        .description("""
                                REST API for managing employees and departments.

                                Error responses follow RFC 9457 (Problem Details for HTTP APIs) \
                                and use the `application/problem+json` media type.""")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Siraj Mahmood")
                                .email("sirajmahmood@gmail.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("http://localhost:8080/api").description("Local development")));
    }
}
