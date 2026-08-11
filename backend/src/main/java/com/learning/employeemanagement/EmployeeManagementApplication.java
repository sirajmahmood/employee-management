package com.learning.employeemanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main application class.
 *
 * @SpringBootApplication is a meta-annotation combining:
 *   - @Configuration       → marks this class as a source of bean definitions
 *   - @EnableAutoConfiguration → tells Spring Boot to auto-configure based on classpath
 *   - @ComponentScan       → scans this package and subpackages for @Component, @Service, etc.
 */
@SpringBootApplication
@EnableJpaAuditing          // enables @CreatedDate / @LastModifiedDate auto-population
@EnableTransactionManagement // enables @Transactional support
@EnableAsync                // enables @Async method execution
@EnableScheduling           // enables @Scheduled tasks
@EnableCaching              // enables @Cacheable / @CacheEvict
public class EmployeeManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeManagementApplication.class, args);
    }
}
