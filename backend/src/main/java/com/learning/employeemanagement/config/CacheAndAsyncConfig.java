package com.learning.employeemanagement.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Demonstrates:
 *   @Bean    → declare a Spring bean from a factory method.
 *   @Primary → when multiple beans match a type, this one is preferred.
 *   @Profile → bean only registered under the named profile (here: !test).
 */
@Configuration
public class CacheAndAsyncConfig {

    @Bean
    @Primary
    @Profile("!test")
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("employees", "departments");
    }

    /**
     * Custom executor used by @Async methods (must be named "taskExecutor"
     * or specified via @Async("name")).
     */
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor exec = new ThreadPoolTaskExecutor();
        exec.setCorePoolSize(4);
        exec.setMaxPoolSize(8);
        exec.setQueueCapacity(50);
        exec.setThreadNamePrefix("AsyncExec-");
        exec.initialize();
        return exec;
    }
}
