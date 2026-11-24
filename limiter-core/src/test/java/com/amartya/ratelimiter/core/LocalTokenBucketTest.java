package com.amartya.ratelimiter.core;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for LocalTokenBucket using a FAKE clock: no sleeping, runs in milliseconds.
 * Remove @Disabled once LocalTokenBucket is implemented.
 */
@Disabled("Enable after implementing LocalTokenBucket (day 8)")
class LocalTokenBucketTest {

    private final AtomicLong fakeNanos = new AtomicLong(0);

    @Test
    void startsFullAndDeniesWhenEmpty() {
        LocalTokenBucket bucket = new LocalTokenBucket(3, 1.0, fakeNanos::get);

        assertThat(bucket.tryAcquire(1).allowed()).isTrue();
        assertThat(bucket.tryAcquire(1).allowed()).isTrue();
        assertThat(bucket.tryAcquire(1).allowed()).isTrue();
        assertThat(bucket.tryAcquire(1).allowed()).isFalse();
    }

    @Test
    void refillsOverTime() {
        LocalTokenBucket bucket = new LocalTokenBucket(1, 1.0, fakeNanos::get);
        assertThat(bucket.tryAcquire(1).allowed()).isTrue();
        assertThat(bucket.tryAcquire(1).allowed()).isFalse();

        fakeNanos.addAndGet(1_000_000_000L); // move the clock 1 second

        assertThat(bucket.tryAcquire(1).allowed()).isTrue();
    }

    @Test
    void neverRefillsAboveCapacity() {
        // TODO: create capacity 2, advance clock by 1 hour, then assert only 2 acquires succeed.
    }

    @Test
    void retryAfterIsSensible() {
        // TODO: empty a bucket with refill 2/sec, then assert retryAfterMs is about 500.
    }
}
