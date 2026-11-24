package com.amartya.ratelimiter.service.config;

import com.amartya.ratelimiter.core.Algorithm;
import com.amartya.ratelimiter.core.FailureMode;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Typed view of the "limiter:" block in application.yml (DONE).
 * Learn: "@ConfigurationProperties vs @Value" (typed, validated, IDE auto-complete).
 */
@ConfigurationProperties(prefix = "limiter")
public record LimiterProperties(int expectedInstances, DefaultPolicy defaultPolicy) {

    public record DefaultPolicy(Algorithm algorithm,
                                long capacity,
                                double refillPerSecond,
                                long windowMs,
                                FailureMode failureMode) {
    }
}
