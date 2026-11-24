package com.amartya.ratelimiter.service.api;

import com.amartya.ratelimiter.service.config.LimiterConfig;
import com.amartya.ratelimiter.service.policy.PolicyRegistry;
import com.amartya.ratelimiter.service.policy.PolicyRepository;
import jakarta.validation.Valid;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * DAY 7: admin API to change policies WITHOUT restarting any instance ("hot reload").
 *
 * Flow you are building:
 *   PUT -> save to Postgres -> publish "reload" on Redis channel -> EVERY instance's PolicyUpdateListener
 *   hears it -> PolicyRegistry.reload() swaps in the new map.
 *
 * Security note for interviews: in production this endpoint needs auth (admin role). Mention it; skip it here.
 */
@RestController
@RequestMapping("/v1/admin/policies")
public class PolicyAdminController {

    private final PolicyRepository repository;
    private final PolicyRegistry registry;
    private final StringRedisTemplate redis;

    public PolicyAdminController(PolicyRepository repository, PolicyRegistry registry, StringRedisTemplate redis) {
        this.repository = repository;
        this.registry = registry;
        this.redis = redis;
    }

    @PutMapping("/{tenantId}/{resource}")
    public ResponseEntity<Void> upsert(@PathVariable String tenantId,
                                       @PathVariable String resource,
                                       @Valid @RequestBody PolicyDto body) {
        // TODO:
        //  1. repository.upsert(body.toPolicy(tenantId, resource));
        //  2. redis.convertAndSend(LimiterConfig.POLICY_UPDATES.getTopic(), tenantId + ":" + resource);
        //  3. return ResponseEntity.noContent().build();
        // Question for NOTES.md: why publish AFTER the DB write, never before?
        throw new UnsupportedOperationException("TODO: PolicyAdminController.upsert");
    }

    @GetMapping
    public List<PolicyDto> list() {
        // TODO: return registry.all() mapped with PolicyDto::from (or read from the repository - which is better and why?)
        throw new UnsupportedOperationException("TODO: PolicyAdminController.list");
    }

    @DeleteMapping("/{tenantId}/{resource}")
    public ResponseEntity<Void> delete(@PathVariable String tenantId, @PathVariable String resource) {
        // TODO: delete in DB, publish the same reload message, return 204
        throw new UnsupportedOperationException("TODO: PolicyAdminController.delete");
    }
}
