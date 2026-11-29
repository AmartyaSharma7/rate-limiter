package com.amartya.ratelimiter.core;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * THE HEADLINE TEST of this project. 64 threads x 100 calls against capacity 100 with ~no refill.
 * A correct limiter allows EXACTLY 100. The naive one allows more.
 *
 * Learn: ExecutorService, CountDownLatch (all threads start at the same moment = maximum contention),
 * AtomicInteger (thread-safe counting in the TEST itself).
 */

class ConcurrencyTest extends RedisTestSupport {

    private static final int THREADS = 64;
    private static final int CALLS_PER_THREAD = 100;

    @Test
    void naiveLimiterLetsTooManyThrough() throws Exception {
        Policy policy = new Policy("acme", "orders", Algorithm.FIXED_WINDOW, 100, 0, 60_000, FailureMode.FAIL_OPEN);
        int allowed = hammer(new NaiveRedisRateLimiter(redis), policy);
        System.out.println("Naive limiter allowed " + allowed + " of 100");  // put this number in your README
        assertThat(allowed).isGreaterThan(100); // proves the race exists
    }

    @Test
    void fixedWindowAllowsExactlyCapacity() throws Exception {
        Policy policy = new Policy("acme", "orders", Algorithm.FIXED_WINDOW, 100, 0, 60_000, FailureMode.FAIL_OPEN);
        int allowed = hammer(new FixedWindowRateLimiter(redis), policy);
        System.out.println("Fixed window allowed " + allowed + " of 100");
        assertThat(allowed).isEqualTo(100);   // INCR is atomic: no lost updates
    }

    @Test
    @Disabled("Enable on day 3")
    void tokenBucketAllowsExactlyCapacity() throws Exception {
        Policy policy = Policy.tokenBucket("acme", "orders", 100, 0.0001);
        int allowed = hammer(new RedisTokenBucketRateLimiter(redis), policy);
        assertThat(allowed).isEqualTo(100);
    }

    @Test
    @Disabled("Enable on day 6")
    void slidingWindowAllowsExactlyLimit() throws Exception {
        // TODO (day 6): same as above with Policy.slidingWindow("acme", "orders", 100, 60_000)
    }

    /** Plumbing (done): fire THREADS x CALLS_PER_THREAD calls at once and count how many were allowed. */
    private int hammer(RateLimiter limiter, Policy policy) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch startGun = new CountDownLatch(1);
        AtomicInteger allowed = new AtomicInteger();
        for (int t = 0; t < THREADS; t++) {
            pool.submit(() -> {
                startGun.await();
                for (int i = 0; i < CALLS_PER_THREAD; i++) {
                    if (limiter.tryAcquire(policy, 1).allowed()) {
                        allowed.incrementAndGet();
                    }
                }
                return null;
            });
        }
        startGun.countDown();
        pool.shutdown();
        assertThat(pool.awaitTermination(60, TimeUnit.SECONDS)).isTrue();
        return allowed.get();
    }
}
