package com.amartya.ratelimiter.core;

import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.time.Instant;

/**
 * DAY 1 EXERCISE: fixed window using INCR + EXPIRE.
 *
 * <h2>What to write</h2>
 * <pre>
 *   1. windowStart = now / windowMs * windowMs
 *   2. key = RedisKeys.fixedWindow(policy, windowStart)
 *   3. Long count = redis.opsForValue().increment(key, cost)     // INCRBY is atomic in Redis
 *   4. if (count == cost) redis.expire(key, Duration.ofMillis(policy.windowMs()))  // first hit sets TTL
 *   5. if (count > capacity) deny with retryAfter = windowStart + windowMs - now
 *   6. else allow with remaining = capacity - count
 * </pre>
 *
 * <h2>Think about (write answers in NOTES.md)</h2>
 * <ul>
 *   <li>INCR is atomic, so the counting race from NaiveRedisRateLimiter is gone. Why?
 *       (Redis executes commands one at a time on a single thread.)</li>
 *   <li>But INCR and EXPIRE are TWO commands. What if the app crashes between them?
 *       (The key never expires. Fix: do both in one Lua script, or SET with NX+PX first.)</li>
 *   <li>Denied requests still incremented the counter. Is that OK? (Discuss.)</li>
 *   <li>The 2x burst at the window boundary: draw it.</li>
 * </ul>
 */
public class FixedWindowRateLimiter implements RateLimiter {

    private final StringRedisTemplate redis;

    public FixedWindowRateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public Decision tryAcquire(Policy policy, int cost) {
        long now = System.currentTimeMillis(); //getting current time
        long windowMs = policy.windowMs(); // 1 min in milisec
        long windowStart = (now / windowMs) * windowMs;
        String key = RedisKeys.fixedWindow(policy, windowStart);
        Long count = redis.opsForValue().increment(key,cost);
        if(count == cost){
            redis.expire(key, Duration.ofMillis(policy.windowMs()));
        }
        if(count > policy.capacity()){
            long retryAfter = windowStart + windowMs - now;
            return Decision.deny(retryAfter);
        }
        long remaining = policy.capacity() - count;
        return Decision.allow(remaining);
    }
}
