--[[
  SLIDING WINDOW LOG (runs atomically inside Redis)
  =================================================
  Called by RedisSlidingWindowRateLimiter.

  KEYS[1] = key, e.g. rl:{acme}:orders:sw   (a Redis SORTED SET; score = request time in ms)
  ARGV[1] = window length in ms
  ARGV[2] = limit (max requests per window)
  ARGV[3] = unique request id (a UUID, so two requests in the same ms are two members)

  Returns: { allowed (1/0), remaining, retry after ms }
  Learn: ZADD, ZREMRANGEBYSCORE, ZCARD, ZRANGE ... WITHSCORES, PEXPIRE.
]]

local key = KEYS[1]
local window = tonumber(ARGV[1])
local limit = tonumber(ARGV[2])
local member = ARGV[3]

local t = redis.call('TIME')
local now = tonumber(t[1]) * 1000 + math.floor(tonumber(t[2]) / 1000)

-- TODO 1: remove entries that fell out of the window
--   redis.call('ZREMRANGEBYSCORE', key, 0, now - window)

-- TODO 2: count what is left
--   local count = redis.call('ZCARD', key)

-- TODO 3: if count < limit:
--     redis.call('ZADD', key, now, member)
--     redis.call('PEXPIRE', key, window)
--     return { 1, limit - count - 1, 0 }

-- TODO 4: otherwise deny. When will a slot free up? When the OLDEST entry leaves the window:
--     local oldest = redis.call('ZRANGE', key, 0, 0, 'WITHSCORES')   -- { member, score }
--     return { 0, 0, tonumber(oldest[2]) + window - now }

return { 0, 0, 0 } -- placeholder: replace with the real logic
