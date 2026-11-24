package com.amartya.ratelimiter.service.api;

import com.amartya.ratelimiter.core.Algorithm;
import com.amartya.ratelimiter.core.FailureMode;
import com.amartya.ratelimiter.core.Policy;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Body of PUT /v1/admin/policies/{tenantId}/{resource} (DONE).
 * Why a separate DTO instead of exposing Policy? The URL already carries tenant + resource, and the API
 * shape should be free to change without touching the core model. Learn: "DTO vs domain model".
 */
public record PolicyDto(@NotNull Algorithm algorithm,
                        @Positive long capacity,
                        double refillPerSecond,
                        long windowMs,
                        @NotNull FailureMode failureMode) {

    public Policy toPolicy(String tenantId, String resource) {
        return new Policy(tenantId, resource, algorithm, capacity, refillPerSecond, windowMs, failureMode);
    }

    public static PolicyDto from(Policy p) {
        return new PolicyDto(p.algorithm(), p.capacity(), p.refillPerSecond(), p.windowMs(), p.failureMode());
    }
}
