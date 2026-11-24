package com.amartya.ratelimiter.core;

/**
 * The single contract every algorithm implements.
 *
 * Design note (talk about this in interviews): callers depend on this INTERFACE, not on Redis.
 * That is why we can wrap any implementation with a circuit breaker (ResilientRateLimiter)
 * or swap in {@link LocalTokenBucket} when Redis is down. Learn: "Strategy pattern", "Decorator pattern".
 */
public interface RateLimiter {

    /**
     * Try to take {@code cost} units for this policy's (tenant, resource).
     * Must be safe to call from many threads AND many JVM instances at once.
     */
    Decision tryAcquire(Policy policy, int cost);
}
