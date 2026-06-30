package com.smartstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * ============================================================
 *  SmartStore API - Main Application Entry Point
 * ============================================================
 *
 *  @SpringBootApplication — Combines:
 *    - @Configuration       → marks this class as a config source
 *    - @EnableAutoConfiguration → autoconfigures Spring beans from classpath
 *    - @ComponentScan       → scans for @Component, @Service, @Repository, etc.
 *
 *  Additional annotations we enable at startup:
 *    - @EnableJpaAuditing  → activates @CreatedDate / @LastModifiedDate on entities
 *    - @EnableCaching      → activates @Cacheable, @CacheEvict, @CachePut
 *    - @EnableAsync        → activates @Async methods (non-blocking execution)
 *    - @EnableScheduling   → activates @Scheduled cron/fixed-rate tasks
 */
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAwareImpl") // Spring Data JPA Auditing
@EnableCaching                                           // Spring Cache
@EnableAsync                                             // Spring Async
@EnableScheduling                                        // Spring Scheduler
public class SmartStoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartStoreApplication.class, args);
    }
}
