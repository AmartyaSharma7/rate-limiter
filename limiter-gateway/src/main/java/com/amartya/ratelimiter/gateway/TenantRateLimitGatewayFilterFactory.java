package com.amartya.ratelimiter.gateway;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;

/**
 * DAY 9: a custom gateway filter that returns 429 Too Many Requests when a tenant is over its limit.
 *
 * <h2>What to write in apply()</h2>
 * <pre>
 *  return (exchange, chain) -> {
 *      1. String tenant = exchange.getRequest().getHeaders().getFirst("X-Tenant-Id");
 *         if null/blank: set status 400 and return exchange.getResponse().setComplete();
 *      2. Policy policy = Policy.tokenBucket(tenant, config.getResource(), config.getCapacity(), config.getRefillPerSecond());
 *      3. return bucket.tryAcquire(policy, 1).flatMap(decision -> {
 *             HttpHeaders h = exchange.getResponse().getHeaders();
 *             h.set("X-RateLimit-Limit", String.valueOf(config.getCapacity()));
 *             h.set("X-RateLimit-Remaining", String.valueOf(decision.remaining()));
 *             if (decision.allowed()) return chain.filter(exchange);
 *             h.set("Retry-After", String.valueOf(Math.max(1, decision.retryAfterMs() / 1000)));   // seconds!
 *             exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
 *             return exchange.getResponse().setComplete();
 *         });
 *  };
 * </pre>
 *
 * <h2>Interview prep</h2>
 * Spring Cloud Gateway already has a RequestRateLimiter filter (Redis token bucket). Read its docs.
 * Be ready to say why you built your own: per-tenant policies from a DB, two algorithms, failure modes,
 * the same limiter shared with a gRPC API. (And: you wanted to understand how it works.)
 * Also: in production the tenant should come from a validated JWT, not a header anyone can set.
 */
@Component
public class TenantRateLimitGatewayFilterFactory
        extends AbstractGatewayFilterFactory<TenantRateLimitGatewayFilterFactory.Config> {

    private final ReactiveTokenBucket bucket;

    public TenantRateLimitGatewayFilterFactory(ReactiveTokenBucket bucket) {
        super(Config.class);
        this.bucket = bucket;
    }

    @Override
    public GatewayFilter apply(Config config) {
        // TODO: replace this pass-through with the steps above.
        return (exchange, chain) -> chain.filter(exchange);
    }

    /** Per-route settings (DONE). A no-arg constructor + setters is what Spring Cloud Gateway expects. */
    public static class Config {
        private String resource;
        private long capacity;
        private double refillPerSecond;

        public Config() {
        }

        public Config(String resource, long capacity, double refillPerSecond) {
            this.resource = resource;
            this.capacity = capacity;
            this.refillPerSecond = refillPerSecond;
        }

        public String getResource() { return resource; }
        public void setResource(String resource) { this.resource = resource; }
        public long getCapacity() { return capacity; }
        public void setCapacity(long capacity) { this.capacity = capacity; }
        public double getRefillPerSecond() { return refillPerSecond; }
        public void setRefillPerSecond(double refillPerSecond) { this.refillPerSecond = refillPerSecond; }
    }
}
