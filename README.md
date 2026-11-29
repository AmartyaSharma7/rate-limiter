# rate-limiter

A distributed rate limiter and API gateway: Redis + Lua for atomic counting, per-tenant policies with hot reload,
fail-open / fail-closed / local fallback behind a circuit breaker, exposed over REST, gRPC and a gateway filter.

> **Status: learning scaffold.** The plumbing (build, config, schema, proto, test harness) is done.
> The core logic is yours to write: every class explains *what* it does, *why*, *what to learn*, and has numbered `TODO` steps.
> Tests start `@Disabled`; enable each one as you finish the matching class.
> Rewrite this README with your own design notes and **measured** numbers when you're done.

## Modules

| Module | What it is |
| --- | --- |
| `limiter-core` | Plain Java library: algorithms, Lua scripts, `Policy`, `Decision`, `LocalTokenBucket` |
| `limiter-service` | Spring Boot app: REST `:8080`, gRPC `:9090`, policies in Postgres, admin API, circuit breaker |
| `limiter-gateway` | Spring Cloud Gateway `:8090` with a custom per-tenant rate-limit filter (reactive) |

## Run it

```bash
docker compose up -d                       # Redis + Postgres
mvn -B -DskipTests install                 # first build: also generates gRPC classes
# then run LimiterServiceApplication and GatewayApplication from IntelliJ
curl -X POST localhost:8080/v1/check -H 'Content-Type: application/json' \
     -d '{"tenantId":"acme","resource":"orders","cost":1}'
```

IntelliJ shows `RateLimitServiceGrpc` in red until the first `mvn compile`. After that, right-click
`limiter-service/target/generated-sources` and choose **Mark Directory as > Generated Sources Root** if it's still red.

## Your path through the TODOs

Tick these off as you go. Commit after each one.

### Week 1: the basic version

- [ ] **Day 1** `RedisKeys` → `NaiveRedisRateLimiter` → enable `ConcurrencyTest#naiveLimiterLetsTooManyThrough` and watch it **fail to limit**. Record the number.
- [ ] **Day 1** `FixedWindowRateLimiter` (INCR + EXPIRE); answer its questions in `NOTES.md`
- [ ] **Day 2** `scripts/token_bucket.lua` (try it in `redis-cli` with `EVAL` first)
- [ ] **Day 3** `RedisTokenBucketRateLimiter`; enable `RedisTokenBucketRateLimiterTest` and `ConcurrencyTest#tokenBucketAllowsExactlyCapacity`
- [ ] **Day 4** `CheckController` (call the token bucket directly for now)
- [ ] **Day 5** Dockerfile build, CI green on GitHub, first README rewrite

### Week 2: the advanced version

- [ ] **Day 6** `scripts/sliding_window.lua` + `RedisSlidingWindowRateLimiter`
- [ ] **Day 7** `PolicyRepository` → `PolicyRegistry` → `PolicyUpdateListener` → `PolicyAdminController`
- [ ] **Day 8** `LocalTokenBucket` (synchronized, then CAS) + `LocalTokenBucketTest`; `ResilientRateLimiter`; enable `CheckControllerTest`
- [ ] **Day 9** `RateLimitGrpcService`; `ReactiveTokenBucket` + `TenantRateLimitGatewayFilterFactory`
- [ ] **Day 10** k6 (`load-test/check.js`), chaos test (`docker compose stop redis` mid-run), metrics on `/actuator/prometheus`, final README

## Results (fill in from YOUR runs)

| Measurement | Value |
| --- |-------|
| Naive limiter: allowed of 100 under 64 threads | 3474  |
| Token bucket: allowed of 100 under 64 threads | _     |
| `/v1/check` p50 / p95 / p99 at _ req/s | _     |
| Behaviour with Redis stopped (per failure mode) | _     |
