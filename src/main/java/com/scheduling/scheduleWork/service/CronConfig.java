package com.scheduling.scheduleWork.service;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CronConfig {

	@Id
	private String jobName;

	private String cronExpression;
}
