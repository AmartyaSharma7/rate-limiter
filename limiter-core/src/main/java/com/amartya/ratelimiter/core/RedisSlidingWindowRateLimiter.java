package com.amartya.ratelimiter.core;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;

/**
 * DAY 6: sliding window LOG, using a Redis sorted set (ZSET) and {@code scripts/sliding_window.lua}.
 *
 * <h2>Data structure</h2>
 * One ZSET per (tenant, resource). Each allowed request adds a member scored by its timestamp.
 * To count "requests in the last windowMs": delete members older than now - windowMs, then ZCARD.
 * Learn: "Redis sorted sets", ZADD, ZREMRANGEBYSCORE, ZCARD, ZRANGE WITHSCORES.
 *
 * <h2>Trade-off to discuss</h2>
 * Exact, but memory = one entry per request in the window. 10k req/min per tenant x 100k tenants = a lot.
 * The "sliding window counter" approximation fixes that with just two counters. Be ready to explain it.
 */
public class RedisSlidingWindowRateLimiter implements RateLimiter {

    private final StringRedisTemplate redis;
    private final DefaultRedisScript<List> script;

    public RedisSlidingWindowRateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
        this.script = new DefaultRedisScript<>();
        this.script.setLocation(new ClassPathResource("scripts/sliding_window.lua"));
        this.script.setResultType(List.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Decision tryAcquire(Policy policy, int cost) {
        // TODO:
        //  1. key = RedisKeys.slidingWindow(policy)
        //  2. requestId = UUID.randomUUID().toString()
        //     Why unique? Two requests in the same millisecond would otherwise be ONE zset member.
        //  3. reply = redis.execute(script, List.of(key), windowMs, limit, requestId)  (all as Strings)
        //  4. map [allowed, remaining, retryAfterMs] to a Decision
        //
        // Stretch: support cost > 1 (add `cost` members). Is it worth it? Write your answer in NOTES.md.
        throw new UnsupportedOperationException("TODO: RedisSlidingWindowRateLimiter.tryAcquire");
    }
}
