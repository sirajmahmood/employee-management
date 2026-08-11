package com.learning.employeemanagement.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Demonstrates:
 *   @Async     → method runs asynchronously on a different thread.
 *   @Scheduled → method runs on a timer.
 */
@Slf4j
@Service
public class NotificationService {

    /**
     * Returns immediately to the caller; the actual work happens on a
     * Spring-managed task executor thread.
     */
    @Async
    public void sendWelcomeEmail(String email) {
        try {
            Thread.sleep(500); // simulate I/O
            log.info("✉️  [async thread {}] Welcome email sent to {}",
                     Thread.currentThread().getName(), email);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Fires every 5 minutes — example of a scheduled job.
     */
    @Scheduled(fixedRate = 300_000)
    public void heartbeat() {
        log.debug("⏱️  Scheduled heartbeat ping");
    }
}
