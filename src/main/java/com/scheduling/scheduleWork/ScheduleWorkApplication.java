package com.scheduling.scheduleWork;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ScheduleWorkApplication {

	public static void main(String[] args) {
		SpringApplication.run(ScheduleWorkApplication.class, args);
	}

}
