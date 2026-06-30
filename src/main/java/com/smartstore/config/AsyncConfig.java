package com.smartstore.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * ============================================================
 *  ASYNC TASK EXECUTOR CONFIGURATION
 * ============================================================
 *
 *  @Async methods run on a separate thread pool (not the request thread).
 *  Use cases: sending emails, pushing notifications, heavy computations.
 *
 *  Without this config, Spring uses a SimpleAsyncTaskExecutor which
 *  creates a new thread per task (no pooling = bad for production).
 *
 *  ThreadPoolTaskExecutor settings:
 *  - corePoolSize:  always-alive threads (ready to pick up work)
 *  - maxPoolSize:   max threads under high load
 *  - queueCapacity: tasks wait here when all threads are busy
 *  - threadNamePrefix: makes async threads identifiable in logs/thread dumps
 */
@Configuration
@Slf4j
public class AsyncConfig implements AsyncConfigurer {

    @Bean(name = "taskExecutor")
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(16);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("SmartStore-Async-");
        executor.setWaitForTasksToCompleteOnShutdown(true);  // graceful shutdown
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    // Called when an @Async method throws an unchecked exception
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) ->
            log.error("Uncaught async exception in method '{}': {}", method.getName(), ex.getMessage(), ex);
    }
}
