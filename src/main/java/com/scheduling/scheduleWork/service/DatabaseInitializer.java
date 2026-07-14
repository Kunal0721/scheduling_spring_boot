package com.scheduling.scheduleWork.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private CronConfigRepository cronConfigRepository;

    @Autowired
    private PendingRecordRepository pendingRecordRepository;

    @Override
    public void run(String... args) throws Exception {
        // Seed dynamic cron expression if empty
        if (!cronConfigRepository.existsById("dynamicJob")) {
            CronConfig config = new CronConfig();
            config.setJobName("dynamicJob");
            config.setCronExpression("*/10 * * * * *"); // Every 10 seconds
            cronConfigRepository.save(config);
            System.out.println("DatabaseInitializer: Initialized dynamic cron expression in MySQL.");
        }

        // Seed pending records to test condition-based email sending
        if (pendingRecordRepository.count() == 0) {
            pendingRecordRepository.save(new PendingRecord("User Registration Record", "PENDING"));
            pendingRecordRepository.save(new PendingRecord("Transaction Invoice Record", "PENDING"));
            pendingRecordRepository.save(new PendingRecord("Archived Log Record", "SENT"));
            System.out.println("DatabaseInitializer: Initialized pending/sent records in MySQL.");
        }
    }
}
