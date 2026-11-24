package com.amartya.ratelimiter.core;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;

/**
 * DAY 8: an in-memory token bucket for ONE JVM. Used as LOCAL_FALLBACK when Redis is down.
 *
 * <h2>Why it is a great interview story</h2>
 * You must make it thread-safe WITHOUT Redis. Two ways, do both:
 * <ol>
 *   <li><b>Version 1 - synchronized:</b> make tryAcquire synchronized, keep `tokens` and `lastRefillNanos`
 *       as plain fields. Simple and correct. Downside: threads queue on one lock.</li>
 *   <li><b>Version 2 - lock-free CAS:</b> pack state into an immutable object (or two longs) inside an
 *       AtomicReference / AtomicLong and loop: read state, compute new state, compareAndSet; retry if it lost.
 *       Learn: "compare-and-swap", "AtomicLong.compareAndSet", "ABA problem", "LongAdder".</li>
 * </ol>
 * Benchmark both with JMH or a simple 64-thread test and write the result in NOTES.md.
 *
 * <h2>Testability</h2>
 * Time comes from an injected {@link LongSupplier} (nanoTime by default) so tests can move a FAKE clock
 * instead of calling Thread.sleep. Learn: "inject the clock".
 *
 * <h2>Steps</h2>
 * <pre>
 *  1. now = clock.getAsLong()
 *  2. elapsed = now - lastRefillNanos
 *  3. tokens = min(capacity, tokens + elapsed * refillPerNano)
 *  4. lastRefillNanos = now
 *  5. if tokens >= cost: tokens -= cost, return allow(floor(tokens))
 *     else: return deny(ceil((cost - tokens) / refillPerNano) converted to ms)
 * </pre>
 * Hint for CAS version: store tokens as "micro-tokens" in a long (tokens * 1_000_000) to avoid doubles.
 */
public class LocalTokenBucket {

    private final long capacity;
    private final double refillPerNano;
    private final LongSupplier clock;

    // State. For the CAS version you will replace these with atomics.
    private double tokens;
    private long lastRefillNanos;

    // Kept here so the import is used; you may use it in the CAS version.
    @SuppressWarnings("unused")
    private final AtomicLong casState = new AtomicLong();

    public LocalTokenBucket(long capacity, double refillPerSecond) {
        this(capacity, refillPerSecond, System::nanoTime);
    }

    public LocalTokenBucket(long capacity, double refillPerSecond, LongSupplier clock) {
        this.capacity = capacity;
        this.refillPerNano = refillPerSecond / 1_000_000_000.0;
        this.clock = clock;
        this.tokens = capacity;
        this.lastRefillNanos = clock.getAsLong();
    }

    public Decision tryAcquire(int cost) {
        // TODO: implement steps 1-5 (start with the synchronized version)
        throw new UnsupportedOperationException("TODO: LocalTokenBucket.tryAcquire");
    }
}
