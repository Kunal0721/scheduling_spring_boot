package com.scheduling.scheduleWork.service;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ScheduledTaskLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskLoggingAspect.class);

    @Around("@annotation(org.springframework.scheduling.annotation.Scheduled)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();
        
        try {
            return joinPoint.proceed();
        } finally {
            long duration = System.currentTimeMillis() - start;
            log.info("Task 17 Aspect: Method {} execution time: {} ms", methodName, duration);
        }
    }
}
