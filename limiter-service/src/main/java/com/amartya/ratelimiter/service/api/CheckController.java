package com.amartya.ratelimiter.service.api;

import com.amartya.ratelimiter.service.policy.PolicyRegistry;
import com.amartya.ratelimiter.service.resilience.ResilientRateLimiter;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * DAY 4: the REST check API. Other services call this before doing expensive work.
 *
 * POST /v1/check  {"tenantId":"acme","resource":"orders","cost":1}
 *   -> 200 {"allowed":true,"remaining":42,"retryAfterMs":0}
 *
 * Design decision (defend it in interviews): ALWAYS return 200 here, even when denied.
 * "Denied" is a normal business answer, not an error of THIS endpoint. The CALLER decides whether to
 * return 429 to its own client. (The gateway filter, by contrast, returns 429 directly because it IS the edge.)
 */
@RestController
@RequestMapping("/v1")
public class CheckController {

    private final PolicyRegistry policies;
    private final ResilientRateLimiter limiter;

    public CheckController(PolicyRegistry policies, ResilientRateLimiter limiter) {
        this.policies = policies;
        this.limiter = limiter;
    }

    @PostMapping("/check")
    public CheckResponse check(@Valid @RequestBody CheckRequest request) {
        // TODO:
        //  1. Policy policy = policies.find(request.tenantId(), request.resource());
        //  2. Decision decision = limiter.tryAcquire(policy, request.cost());
        //  3. return CheckResponse.from(decision);
        // Day 4 shortcut: before ResilientRateLimiter exists, call RedisTokenBucketRateLimiter directly.
        throw new UnsupportedOperationException("TODO: CheckController.check");
    }
}
