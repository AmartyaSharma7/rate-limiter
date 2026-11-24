package com.amartya.ratelimiter.core;

/**
 * Builds Redis key names. Small class, big interview topic.
 *
 * <h2>TODO (day 1, 10 minutes)</h2>
 * Return keys shaped like:  rl:{acme}:orders:tb   (token bucket)
 *                           rl:{acme}:orders:sw   (sliding window)
 *                           rl:{acme}:orders:fw:<windowStartMillis>  (fixed window)
 *
 * <h2>Why the curly braces?</h2>
 * In Redis Cluster, a key is assigned to a shard by hashing it. If a key contains {...}, ONLY the part
 * inside the braces is hashed (a "hash tag"). So every key of tenant "acme" lands on the same shard.
 * A Lua script may only touch keys on ONE shard, so this matters as soon as you shard Redis.
 * Learn: "Redis Cluster hash slots", "hash tags".
 */
public final class RedisKeys {

    private RedisKeys() {
    }

    public static String tokenBucket(Policy policy) {
        // TODO: return "rl:{" + tenant + "}:" + resource + ":tb"
        throw new UnsupportedOperationException("TODO: RedisKeys.tokenBucket");
    }

    public static String slidingWindow(Policy policy) {
        // TODO: same pattern, suffix ":sw"
        throw new UnsupportedOperationException("TODO: RedisKeys.slidingWindow");
    }

    public static String fixedWindow(Policy policy, long windowStartMillis) {
        // TODO: same pattern, suffix ":fw:" + windowStartMillis
        throw new UnsupportedOperationException("TODO: RedisKeys.fixedWindow");
    }
}
