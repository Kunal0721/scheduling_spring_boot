package com.scheduling.scheduleWork.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;

@Configuration
public class DynamicSchedulerConfig implements SchedulingConfigurer {

    @Autowired
    private CronConfigRepository cronConfigRepository;

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        taskRegistrar.addTriggerTask(
            () -> {
                System.out.println("Task 14: Dynamic cron job execution running from DB configuration...");
            },
            triggerContext -> {
                String cron = getCronFromDatabase();
                CronTrigger trigger = new CronTrigger(cron);
                return trigger.nextExecution(triggerContext);
            }
        );
    }

    private String getCronFromDatabase() {
        return cronConfigRepository.findById("dynamicJob")
                .map(CronConfig::getCronExpression)
                .orElse("*/10 * * * * *"); // Default: every 10 seconds if not present
    }
}
