package com.amartya.ratelimiter.core;

import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

/**
 * DAY 1 EXERCISE: a deliberately BROKEN limiter. Build it, then prove it is broken.
 *
 * <h2>What to write</h2>
 * A fixed-window counter done the WRONG way: read, check in Java, then write.
 * <pre>
 *   1. key = RedisKeys.fixedWindow(policy, currentWindowStart)
 *   2. String current = redis.opsForValue().get(key)          // READ
 *   3. long count = current == null ? 0 : Long.parseLong(current)
 *   4. if (count + cost > policy.capacity()) return Decision.deny(...)
 *   5. redis.opsForValue().set(key, String.valueOf(count + cost), Duration.ofMillis(policy.windowMs()))  // WRITE
 *   6. return Decision.allow(policy.capacity() - count - cost)
 * </pre>
 *
 * <h2>Why it is broken (the whole point of this project)</h2>
 * Between step 2 and step 5 another thread/instance can read the SAME old value.
 * Both see 99, both allow, both write 100: 101 requests got through.
 * This is a "check-then-act" race condition.
 *
 * Then run {@code ConcurrencyTest#naiveLimiterLetsTooManyThrough} and watch it fail.
 * Put the numbers ("naive version allowed 137 of 100") in your README: it is a great story.
 * The fix is to make read+check+write ONE atomic operation inside Redis: see {@link RedisTokenBucketRateLimiter}.
 */
public class NaiveRedisRateLimiter implements RateLimiter {

    private final StringRedisTemplate redis;

    public NaiveRedisRateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public Decision tryAcquire(Policy policy, int cost) {
        long now = System.currentTimeMillis();
        long window_Ms = policy.windowMs();
        long currentWindowStartTime = (now/window_Ms) * window_Ms;
        String key = RedisKeys.fixedWindow(policy,currentWindowStartTime);
        String current = redis.opsForValue().get(key);   //read the current value
        long count  = current == null ? 0 : Long.parseLong(current);
        if(count+cost > policy.capacity()){
            long retryAfter = currentWindowStartTime+window_Ms-now;
            return Decision.deny(retryAfter);
        }
        long newCount = count+cost;
        redis.opsForValue().set(
                key,
                String.valueOf(newCount),
                Duration.ofMillis(window_Ms)
        );
        return Decision.allow(policy.capacity()-newCount);
    }
}
