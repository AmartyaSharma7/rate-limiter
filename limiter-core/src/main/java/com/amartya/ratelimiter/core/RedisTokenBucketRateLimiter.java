package com.amartya.ratelimiter.core;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;

/**
 * THE CORE OF THE PROJECT (days 2-3): token bucket executed atomically inside Redis via Lua.
 *
 * <h2>How it works</h2>
 * All the logic lives in {@code resources/scripts/token_bucket.lua} (write that first!).
 * This class only: builds the key, passes arguments, and turns the script's reply into a {@link Decision}.
 *
 * <h2>Why Lua?</h2>
 * Redis runs a script start-to-finish before running any other command, so "read tokens, refill,
 * check, write" cannot interleave with another instance. That kills the race from NaiveRedisRateLimiter.
 * Interview follow-up: why not MULTI/EXEC? (A transaction cannot branch on a value it read.)
 * Why not WATCH? (Optimistic retry loops get slow under contention; Lua is one round trip.)
 *
 * <h2>Spring detail</h2>
 * DefaultRedisScript computes the script's SHA1; Spring calls EVALSHA (cheap) and falls back to
 * EVAL the first time Redis hasn't cached the script yet. Learn: "EVAL vs EVALSHA", "SCRIPT LOAD".
 */
public class RedisTokenBucketRateLimiter implements RateLimiter {

    private final StringRedisTemplate redis;
    private final DefaultRedisScript<List> script;

    public RedisTokenBucketRateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
        // Plumbing (done): load the Lua file from the classpath once, at construction time.
        this.script = new DefaultRedisScript<>();
        this.script.setLocation(new ClassPathResource("scripts/token_bucket.lua"));
        this.script.setResultType(List.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Decision tryAcquire(Policy policy, int cost) {
        // TODO:
        //  1. String key = RedisKeys.tokenBucket(policy);
        //  2. double refillPerMs = policy.refillPerSecond() / 1000.0;
        //  3. List<Long> reply = redis.execute(script, List.of(key),
        //         String.valueOf(policy.capacity()), String.valueOf(refillPerMs), String.valueOf(cost));
        //     (StringRedisTemplate needs every ARGV as a String.)
        //  4. reply = [allowed (1/0), remainingTokens, retryAfterMs]
        //     return new Decision(reply.get(0) == 1L, reply.get(1), reply.get(2));
        //
        // Gotcha to note in NOTES.md: Redis converts Lua numbers to INTEGERS on the way out
        // (2.7 becomes 2). That's why the script returns math.floor(tokens).
        throw new UnsupportedOperationException("TODO: RedisTokenBucketRateLimiter.tryAcquire");
    }
}
