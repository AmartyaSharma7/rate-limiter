package com.amartya.ratelimiter.core;

import java.util.Objects;

/**
 * A rate-limit rule for one (tenant, resource) pair, e.g. tenant "acme" may call "orders" 100 times, refilling 10/sec.
 *
 * @param tenantId        who is calling (a customer / API key owner)
 * @param resource        what they call (a route or API name)
 * @param algorithm       TOKEN_BUCKET or SLIDING_WINDOW
 * @param capacity        token bucket: max tokens; sliding window: max requests per window
 * @param refillPerSecond token bucket only: tokens added per second
 * @param windowMs        sliding/fixed window only: window length in milliseconds
 * @param failureMode     what to do when Redis is unavailable
 *
 * The compact constructor below validates input. This one is DONE for you as an example of
 * "fail fast on bad config". Notice it is a record: two Policy objects with the same values are equal.
 */
public record Policy(String tenantId,
                     String resource,
                     Algorithm algorithm,
                     long capacity,
                     double refillPerSecond,
                     long windowMs,
                     FailureMode failureMode) {

    public Policy {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(resource, "resource");
        Objects.requireNonNull(algorithm, "algorithm");
        Objects.requireNonNull(failureMode, "failureMode");
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be > 0");
        }
        if (algorithm == Algorithm.TOKEN_BUCKET && refillPerSecond <= 0) {
            throw new IllegalArgumentException("token bucket needs refillPerSecond > 0");
        }
        if (algorithm != Algorithm.TOKEN_BUCKET && windowMs <= 0) {
            throw new IllegalArgumentException("window algorithms need windowMs > 0");
        }
    }

    /** Convenience factory for tests and defaults. */
    public static Policy tokenBucket(String tenant, String resource, long capacity, double refillPerSecond) {
        return new Policy(tenant, resource, Algorithm.TOKEN_BUCKET, capacity, refillPerSecond, 0, FailureMode.FAIL_OPEN);
    }

    public static Policy slidingWindow(String tenant, String resource, long limit, long windowMs) {
        return new Policy(tenant, resource, Algorithm.SLIDING_WINDOW, limit, 0, windowMs, FailureMode.FAIL_OPEN);
    }
}
