package com.scheduling.scheduleWork.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
public class SchedulerPoolConfig {

    private static final Logger log = LoggerFactory.getLogger(SchedulerPoolConfig.class);

    @Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(10); // Task 16: Set pool size to enable parallel task execution
        scheduler.setThreadNamePrefix("Scheduled-Task-Pool-");
        
        // Task 18: Global Error Handler to log and handle exceptions inside scheduled tasks
        scheduler.setErrorHandler(throwable -> {
            log.error("Task 18 Global Error Handler: Caught unhandled exception in scheduled job: {}", throwable.getMessage(), throwable);
        });
        
        scheduler.initialize();
        return scheduler;
    }
}
