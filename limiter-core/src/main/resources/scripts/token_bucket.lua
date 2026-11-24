--[[
  TOKEN BUCKET (runs atomically inside Redis)
  ===========================================
  Called by RedisTokenBucketRateLimiter.

  KEYS[1] = bucket key, e.g. rl:{acme}:orders:tb   (a Redis HASH with fields "tokens" and "ts")
  ARGV[1] = capacity            (max tokens)
  ARGV[2] = refill per ms       (tokens added per millisecond, can be fractional)
  ARGV[3] = requested tokens    (usually 1)

  Returns: { allowed (1 or 0), remaining tokens (integer), retry after ms }

  Try it by hand first in redis-cli:
    docker exec -it <redis-container> redis-cli
    EVAL "<paste script>" 1 rl:{acme}:orders:tb 10 0.01 1
  Learn: "Redis EVAL", "Lua tables are 1-indexed", "Redis HASH (HMGET/HSET)".
]]

local key = KEYS[1]
local capacity = tonumber(ARGV[1])
local refill_per_ms = tonumber(ARGV[2])
local requested = tonumber(ARGV[3])

-- Use Redis's own clock, NOT the caller's: different app servers' clocks drift apart.
-- TIME returns { seconds, microseconds }.
local t = redis.call('TIME')
local now = tonumber(t[1]) * 1000 + math.floor(tonumber(t[2]) / 1000)

-- TODO 1: read the current state
--   local data = redis.call('HMGET', key, 'tokens', 'ts')
--   local tokens = tonumber(data[1])
--   local ts = tonumber(data[2])
--   If tokens is nil, this is a brand-new bucket: start it FULL (tokens = capacity, ts = now).

-- TODO 2: refill for the time that passed, but never above capacity
--   tokens = math.min(capacity, tokens + math.max(0, now - ts) * refill_per_ms)
--   (math.max guards against a clock going backwards)

-- TODO 3: decide
--   If tokens >= requested: subtract, allowed = 1, retry_after = 0
--   Else: allowed = 0, retry_after = math.ceil((requested - tokens) / refill_per_ms)

-- TODO 4: write the new state back
--   redis.call('HSET', key, 'tokens', tokens, 'ts', now)

-- TODO 5: let idle buckets disappear (saves memory for millions of tenants)
--   A bucket untouched for capacity / refill_per_ms ms would be full again anyway, so it is safe to delete.
--   redis.call('PEXPIRE', key, math.ceil(capacity / refill_per_ms) * 2)

-- TODO 6: return { allowed, math.floor(tokens), retry_after }
--   Remember: Redis turns Lua numbers into integers on the way out.

return { 0, 0, 0 } -- placeholder: replace with the real return
