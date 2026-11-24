package com.amartya.ratelimiter.service.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Body of POST /v1/check (DONE).
 * Bean Validation annotations reject bad input with 400 before your code runs (needs @Valid in the controller).
 */
public record CheckRequest(@NotBlank String tenantId,
                           @NotBlank String resource,
                           @Min(1) int cost) {
}
