package com.amartya.ratelimiter.service.resilience;

import com.amartya.ratelimiter.core.Decision;
import com.amartya.ratelimiter.core.LocalTokenBucket;
import com.amartya.ratelimiter.core.Policy;
import com.amartya.ratelimiter.core.RedisSlidingWindowRateLimiter;
import com.amartya.ratelimiter.core.RedisTokenBucketRateLimiter;
import com.amartya.ratelimiter.service.config.LimiterProperties;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * DAY 8: the class that keeps your API alive when Redis is not.
 *
 * <h2>Responsibilities</h2>
 * <ol>
 *   <li><b>Route</b> by algorithm: TOKEN_BUCKET -> RedisTokenBucketRateLimiter, SLIDING_WINDOW -> RedisSlidingWindowRateLimiter.</li>
 *   <li><b>Protect</b> the Redis call with a circuit breaker named "redis" (configured in application.yml).
 *       Closed = calls flow. Open = we stop calling Redis for 10s and go straight to the fallback.
 *       Half-open = let 3 calls through to test recovery. Learn: "circuit breaker pattern" (Michael Nygard, Release It!).</li>
 *   <li><b>Fall back</b> by policy.failureMode(): FAIL_OPEN -> allow, FAIL_CLOSED -> deny,
 *       LOCAL_FALLBACK -> a per-(tenant,resource) LocalTokenBucket with capacity / expectedInstances.</li>
 *   <li><b>Measure</b>: count decisions and fallbacks with Micrometer so you can SEE it on /actuator/prometheus.</li>
 * </ol>
 *
 * Learn: "Decorator pattern" (this wraps the real limiters), "graceful degradation".
 */
@Component
public class ResilientRateLimiter {

    private final RedisTokenBucketRateLimiter tokenBucket;
    private final RedisSlidingWindowRateLimiter slidingWindow;
    private final CircuitBreaker circuitBreaker;
    private final LimiterProperties properties;
    private final MeterRegistry meters;

    /** One local bucket per policy key, created lazily. computeIfAbsent is atomic in ConcurrentHashMap. */
    private final Map<String, LocalTokenBucket> localBuckets = new ConcurrentHashMap<>();

    public ResilientRateLimiter(RedisTokenBucketRateLimiter tokenBucket,
                                RedisSlidingWindowRateLimiter slidingWindow,
                                CircuitBreakerRegistry circuitBreakers,
                                LimiterProperties properties,
                                MeterRegistry meters) {
        this.tokenBucket = tokenBucket;
        this.slidingWindow = slidingWindow;
        this.circuitBreaker = circuitBreakers.circuitBreaker("redis");
        this.properties = properties;
        this.meters = meters;
    }

    public Decision tryAcquire(Policy policy, int cost) {
        // TODO:
        //  try {
        //      Decision d = circuitBreaker.executeSupplier(() -> route(policy, cost));
        //      meters.counter("ratelimit_decisions_total", "allowed", String.valueOf(d.allowed())).increment();
        //      return d;
        //  } catch (Exception e) {   // includes CallNotPermittedException when the breaker is OPEN
        //      meters.counter("ratelimit_fallback_total", "mode", policy.failureMode().name()).increment();
        //      return fallback(policy, cost);
        //  }
        throw new UnsupportedOperationException("TODO: ResilientRateLimiter.tryAcquire");
    }

    private Decision route(Policy policy, int cost) {
        // TODO: switch (policy.algorithm()) { case TOKEN_BUCKET -> ...; case SLIDING_WINDOW -> ...; default -> throw }
        //       Java 21 "switch expressions" with pattern matching make this neat.
        throw new UnsupportedOperationException("TODO: ResilientRateLimiter.route");
    }

    private Decision fallback(Policy policy, int cost) {
        // TODO:
        //  FAIL_OPEN      -> Decision.allow(-1)        (-1 = "unknown remaining")
        //  FAIL_CLOSED    -> Decision.deny(1000)
        //  LOCAL_FALLBACK -> localBuckets.computeIfAbsent(policy.tenantId() + ":" + policy.resource(),
        //                       k -> new LocalTokenBucket(Math.max(1, policy.capacity() / properties.expectedInstances()),
        //                                                  refillFor(policy) / properties.expectedInstances()))
        //                    .tryAcquire(cost)
        // Question for NOTES.md: sliding-window policies have no refill rate. What refill do you use for their
        // local fallback? (Hint: capacity / window in seconds.)
        throw new UnsupportedOperationException("TODO: ResilientRateLimiter.fallback");
    }
}
