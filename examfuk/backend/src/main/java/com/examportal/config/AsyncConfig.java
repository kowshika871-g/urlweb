package com.examportal.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableAsync
@EnableScheduling
@EnableRetry
public class AsyncConfig {
    // Async configuration for email sending and scheduled tasks
    // Retry configuration for email sending with exponential backoff
}
