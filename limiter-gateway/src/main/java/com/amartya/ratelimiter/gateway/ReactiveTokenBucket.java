package com.amartya.ratelimiter.gateway;

import com.amartya.ratelimiter.core.Decision;
import com.amartya.ratelimiter.core.Policy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * DAY 9: the token bucket again, but NON-BLOCKING.
 *
 * <h2>Why not just reuse RedisTokenBucketRateLimiter?</h2>
 * That class uses StringRedisTemplate, which BLOCKS the calling thread while waiting for Redis.
 * The gateway runs on a handful of Netty event-loop threads. Block one and every request on it stalls.
 * So we run the SAME Lua script (scripts/token_bucket.lua from limiter-core) through ReactiveStringRedisTemplate,
 * which returns a Mono/Flux instead of blocking. Learn: "Project Reactor: Mono vs Flux", "non-blocking I/O".
 */
@Component
public class ReactiveTokenBucket {

    private final ReactiveStringRedisTemplate redis;
    private final DefaultRedisScript<List> script;

    public ReactiveTokenBucket(ReactiveStringRedisTemplate redis) {
        this.redis = redis;
        this.script = new DefaultRedisScript<>();
        this.script.setLocation(new ClassPathResource("scripts/token_bucket.lua"));
        this.script.setResultType(List.class);
    }

    @SuppressWarnings("unchecked")
    public Mono<Decision> tryAcquire(Policy policy, int cost) {
        // TODO:
        //  String key = RedisKeys.tokenBucket(policy);
        //  return redis.execute(script, List.of(key),
        //                       List.of(String.valueOf(policy.capacity()),
        //                               String.valueOf(policy.refillPerSecond() / 1000.0),
        //                               String.valueOf(cost)))
        //          .next()                                   // execute() returns a Flux; we want one reply
        //          .map(reply -> { List<Long> r = (List<Long>) reply; return new Decision(r.get(0) == 1L, r.get(1), r.get(2)); });
        //  Stretch: .timeout(Duration.ofMillis(50)) and .onErrorReturn(Decision.allow(-1))  -> fail-open at the edge
        return Mono.error(new UnsupportedOperationException("TODO: ReactiveTokenBucket.tryAcquire"));
    }
}
