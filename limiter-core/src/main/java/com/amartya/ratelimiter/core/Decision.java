package com.amartya.ratelimiter.core;

/**
 * The answer to "may this request go ahead?".
 *
 * @param allowed      true = let the request through
 * @param remaining    tokens / slots left after this request (for the X-RateLimit-Remaining header)
 * @param retryAfterMs when denied: how long until a retry could succeed (for the Retry-After header)
 *
 * Java records: immutable data carriers. Learn: "Java records", why immutability helps with concurrency.
 */
public record Decision(boolean allowed, long remaining, long retryAfterMs) {

    public static Decision allow(long remaining) {
        return new Decision(true, remaining, 0);
    }

    public static Decision deny(long retryAfterMs) {
        return new Decision(false, 0, retryAfterMs);
    }
}
