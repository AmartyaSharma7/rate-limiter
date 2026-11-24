package com.amartya.ratelimiter.service.policy;

import com.amartya.ratelimiter.service.config.LimiterConfig;
import jakarta.annotation.PostConstruct;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

/**
 * DAY 7: hears "policies changed" on the Redis channel and tells PolicyRegistry to reload.
 *
 * Learn: "Redis pub/sub" (fire-and-forget, no history, no ack: if you're not listening, you miss it)
 * vs "Redis Streams" / Kafka (durable, replayable). Why is pub/sub acceptable here? (We have the 60s
 * scheduled reload as a backstop, and a policy being stale for up to 60s is fine.)
 */
@Component
public class PolicyUpdateListener implements MessageListener {

    private final PolicyRegistry registry;
    private final RedisMessageListenerContainer container;

    public PolicyUpdateListener(PolicyRegistry registry, RedisMessageListenerContainer container) {
        this.registry = registry;
        this.container = container;
    }

    @PostConstruct
    void subscribe() {
        // TODO: container.addMessageListener(this, LimiterConfig.POLICY_UPDATES);
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        // TODO: log the message body (new String(message.getBody())) and call registry.reload()
        //  Stretch: reload only the one policy named in the message instead of everything.
    }
}
