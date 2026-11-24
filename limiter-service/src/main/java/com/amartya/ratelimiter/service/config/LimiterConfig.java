package com.amartya.ratelimiter.service.config;

import com.amartya.ratelimiter.core.RedisSlidingWindowRateLimiter;
import com.amartya.ratelimiter.core.RedisTokenBucketRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

/**
 * Wiring (DONE). limiter-core classes are plain Java (no @Component), so we create them as beans here.
 * Learn: "@Bean vs @Component", "why keep the core library free of Spring annotations".
 */
@Configuration
public class LimiterConfig {

    /** Redis pub/sub channel used to tell every instance "policies changed, reload". */
    public static final ChannelTopic POLICY_UPDATES = new ChannelTopic("ratelimit:policy-updates");

    @Bean
    RedisTokenBucketRateLimiter tokenBucketRateLimiter(StringRedisTemplate redis) {
        return new RedisTokenBucketRateLimiter(redis);
    }

    @Bean
    RedisSlidingWindowRateLimiter slidingWindowRateLimiter(StringRedisTemplate redis) {
        return new RedisSlidingWindowRateLimiter(redis);
    }

    /** Container that runs Redis pub/sub listeners on background threads. PolicyUpdateListener registers itself on it. */
    @Bean
    RedisMessageListenerContainer redisMessageListenerContainer(RedisConnectionFactory factory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(factory);
        return container;
    }
}
