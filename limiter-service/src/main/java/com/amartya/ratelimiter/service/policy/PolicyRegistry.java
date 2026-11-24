package com.amartya.ratelimiter.service.policy;

import com.amartya.ratelimiter.core.Policy;
import com.amartya.ratelimiter.service.config.LimiterProperties;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * DAY 7: in-memory policy cache, read on EVERY request, so it must be fast and thread-safe.
 *
 * <h2>The pattern: copy-on-write with an AtomicReference</h2>
 * Readers do {@code current.get().get(key)} with no locks. A reload builds a BRAND NEW immutable map and
 * swaps it in with {@code current.set(newMap)}. Readers see either the whole old map or the whole new map,
 * never a half-built one. Learn: "AtomicReference", "immutable snapshots", "Map.copyOf".
 * Interview question: why not ConcurrentHashMap and update entries one by one? (A reader could see a mix
 * of old and new policies mid-reload; deletes are harder; this is simpler to reason about.)
 *
 * <h2>Two reload triggers</h2>
 * 1. PolicyUpdateListener calls reload() when the admin API publishes on Redis.
 * 2. @Scheduled every 60s as a SAFETY NET: Redis pub/sub is fire-and-forget, so an instance that was
 *    restarting or briefly disconnected misses messages.
 */
@Component
public class PolicyRegistry {

    /** Key used in the map. Records give equals/hashCode for free. */
    public record PolicyKey(String tenantId, String resource) {
    }

    private final PolicyRepository repository;
    private final LimiterProperties properties;
    private final AtomicReference<Map<PolicyKey, Policy>> current = new AtomicReference<>(Map.of());

    public PolicyRegistry(PolicyRepository repository, LimiterProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    /** Load once the app is fully started (DB is migrated by then). */
    @EventListener(ApplicationReadyEvent.class)
    public void loadOnStartup() {
        reload();
    }

    @Scheduled(fixedDelayString = "PT60S")
    public void reload() {
        // TODO:
        //  1. List<Policy> all = repository.findAll();
        //  2. Build Map<PolicyKey, Policy> (stream + Collectors.toMap), then Map.copyOf(...) to make it immutable
        //  3. current.set(newMap);
        //  4. log how many policies were loaded (use org.slf4j.Logger)
        // What if the DB is down during a scheduled reload? Catch the exception and KEEP the old map. Why?
    }

    public Policy find(String tenantId, String resource) {
        // TODO: look up PolicyKey(tenantId, resource); if missing, build a Policy from properties.defaultPolicy()
        throw new UnsupportedOperationException("TODO: PolicyRegistry.find");
    }

    public Collection<Policy> all() {
        return current.get().values();
    }
}
