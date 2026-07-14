package com.scheduling.scheduleWork.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ScheduledTasksService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTasksService.class);

    @Autowired
    private StockPriceRepository stockPriceRepository;

    @Autowired
    private PendingRecordRepository pendingRecordRepository;

    private final AtomicBoolean task15Running = new AtomicBoolean(false);

    // 1. Run a method every 5 seconds
    @Scheduled(fixedRate = 5000)
    public void runEvery5Seconds() {
        log.info("Task 1: Method running every 5 seconds. Current time: {}", LocalDateTime.now());
    }

    // 2. Run a task every minute
    @Scheduled(cron = "0 * * * * *")
    public void runEveryMinute() {
        log.info("Task 2: Task running every minute. Current time: {}", LocalDateTime.now());
    }

    // 3. Run a task daily at 9:30 AM
    @Scheduled(cron = "0 30 9 * * *")
    public void runDailyAt930() {
        log.info("Task 3: Task running daily at 9:30 AM. Current time: {}", LocalDateTime.now());
    }

    // 4. Run a job every Monday at 10 AM
    @Scheduled(cron = "0 0 10 * * MON")
    public void runMondayAt10AM() {
        log.info("Task 4: Job running every Monday at 10 AM. Current time: {}", LocalDateTime.now());
    }

    // 5. Run a task every 10 minutes
    @Scheduled(cron = "0 */10 * * * *")
    public void runEvery10Minutes() {
        log.info("Task 5: Task running every 10 minutes. Current time: {}", LocalDateTime.now());
    }

    // 6. Run a task every weekday at 6 PM
    @Scheduled(cron = "0 0 18 * * MON-FRI")
    public void runWeekdayAt6PM() {
        log.info("Task 6: Task running every weekday at 6 PM. Current time: {}", LocalDateTime.now());
    }

    // 7. Run a task on the 1st of every month
    @Scheduled(cron = "0 0 0 1 * *")
    public void runOnFirstOfMonth() {
        log.info("Task 7: Task running on the 1st of every month. Current time: {}", LocalDateTime.now());
    }

    // 8. Run a job every 30 seconds
    @Scheduled(fixedRate = 30000)
    public void runEvery30Seconds() {
        log.info("Task 8: Job running every 30 seconds. Current time: {}", LocalDateTime.now());
    }

    // 9. Run a cleanup job every Sunday at midnight
    @Scheduled(cron = "0 0 0 * * SUN")
    public void runCleanupSundayMidnight() {
        log.info("Task 9: Cleanup job running every Sunday at midnight. Current time: {}", LocalDateTime.now());
    }

    // 10. Run a job every 2 hours
    @Scheduled(cron = "0 0 */2 * * *")
    public void runEvery2Hours() {
        log.info("Task 10: Job running every 2 hours. Current time: {}", LocalDateTime.now());
    }

    // 11. Fetch stock prices every 10 seconds and store in DB
    @Scheduled(fixedRate = 10000)
    public void fetchStockPrices() {
        double randomPrice = 120.0 + (Math.random() * 30.0);
        StockPrice priceEntity = new StockPrice("AAPL", randomPrice, LocalDateTime.now());
        stockPriceRepository.save(priceEntity);
        log.info("Task 11: Fetched stock price for AAPL: {} and saved in database.", randomPrice);
    }

    // 12. Send email only if there are pending records
    // We execute this query check periodically (e.g. every 15 seconds)
    @Scheduled(fixedRate = 15000)
    public void sendEmailIfPending() {
        long pendingCount = pendingRecordRepository.countByStatus("PENDING");
        if (pendingCount > 0) {
            log.info("Task 12: Found {} pending records. Sending consolidated email alert...", pendingCount);
            
            // Mark pending records as SENT after email processing
            List<PendingRecord> pendingRecords = pendingRecordRepository.findByStatus("PENDING");
            for (PendingRecord record : pendingRecords) {
                record.setStatus("SENT");
            }
            pendingRecordRepository.saveAll(pendingRecords);
            log.info("Task 12: Successfully processed and marked pending records as SENT.");
        } else {
            log.info("Task 12: No pending records found. Skipping email sending.");
        }
    }

    // 13. Run a task only between 9 AM to 5 PM (every 15 min)
    // We trigger every 15 minutes, and check the time range dynamically inside the method
    @Scheduled(cron = "0 */15 9-17 * * *")
    public void runBetween9and5() {
        LocalTime now = LocalTime.now();
        if (now.isBefore(LocalTime.of(9, 0)) || now.isAfter(LocalTime.of(17, 0))) {
            log.info("Task 13: Scheduled task triggered, but current time {} is outside the 9 AM - 5 PM window. Skipping execution.", now);
            return;
        }
        log.info("Task 13: Running within 9 AM to 5 PM window. Current time: {}", now);
    }

    // 15. Prevent duplicate execution if previous task is still running
    // We schedule it at a short fixedRate (2000 ms), but simulate a execution duration of 4000 ms.
    @Scheduled(fixedRate = 2000)
    public void runPreventingDuplicate() {
        if (!task15Running.compareAndSet(false, true)) {
            log.warn("Task 15 Alert: Previous execution is still running! Skipping execution to avoid overlap.");
            return;
        }
        try {
            log.info("Task 15: Execution started...");
            // Simulate heavy processing
            Thread.sleep(4000);
            log.info("Task 15: Execution finished.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Task 15: Interrupted exception caught", e);
        } finally {
            task15Running.set(false);
        }
    }

    // 18. Handle exception inside scheduled method
    // Throw an exception inside the scheduled task periodically to show handling.
    // Local try-catch handles it cleanly without bubbling up to TaskScheduler.
    @Scheduled(fixedRate = 20000)
    public void taskWithExceptionHandling() {
        try {
            log.info("Task 18: Running exception handling test...");
            if (Math.random() > 0.5) {
                throw new RuntimeException("Simulated unexpected processing error!");
            }
            log.info("Task 18: Task finished successfully.");
        } catch (Exception e) {
            log.error("Task 18 Local Handler: Caught and handled exception inside method: {}", e.getMessage());
        }
    }

    // 18b. Showing unhandled exception for Global Error Handler (configured in SchedulerPoolConfig)
    @Scheduled(fixedRate = 30000)
    public void taskWithGlobalExceptionHandling() {
        log.info("Task 18 (Global test): Throwing unhandled exception to trigger global error handler...");
        throw new RuntimeException("Simulated uncaught exception to test ThreadPoolTaskScheduler ErrorHandler!");
    }
}
