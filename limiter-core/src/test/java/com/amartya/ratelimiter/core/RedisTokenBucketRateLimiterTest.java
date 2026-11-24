package com.amartya.ratelimiter.core;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests: the Lua script against a real Redis (Testcontainers, needs Docker running).
 * Unit tests check one class in isolation; these check your code + Redis together.
 */
@Disabled("Enable after token_bucket.lua + RedisTokenBucketRateLimiter are done (day 3)")
class RedisTokenBucketRateLimiterTest extends RedisTestSupport {

    @Test
    void allowsUpToCapacityThenDenies() {
        RateLimiter limiter = new RedisTokenBucketRateLimiter(redis);
        Policy policy = Policy.tokenBucket("acme", "orders", 10, 0.001); // almost no refill

        for (int i = 0; i < 10; i++) {
            assertThat(limiter.tryAcquire(policy, 1).allowed()).as("request %d", i).isTrue();
        }
        Decision eleventh = limiter.tryAcquire(policy, 1);
        assertThat(eleventh.allowed()).isFalse();
        assertThat(eleventh.retryAfterMs()).isPositive();
    }

    @Test
    void refillsAfterWaiting() throws InterruptedException {
        // TODO: capacity 1, refill 10/sec. Take 1 (allowed), take 1 (denied), sleep 150 ms, take 1 (allowed).
    }

    @Test
    void tenantsAreIsolated() {
        // TODO: empty tenant "acme"'s bucket, then assert tenant "globex" is still allowed.
    }

    @Test
    void idleBucketsExpire() {
        // TODO: after one call, assert redis.getExpire(key) > 0. Why does this matter at scale?
    }
}
