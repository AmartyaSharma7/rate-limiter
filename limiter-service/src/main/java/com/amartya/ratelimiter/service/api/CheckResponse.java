package com.amartya.ratelimiter.service.api;

import com.amartya.ratelimiter.core.Decision;

/** Response of POST /v1/check (DONE). */
public record CheckResponse(boolean allowed, long remaining, long retryAfterMs) {

    public static CheckResponse from(Decision d) {
        return new CheckResponse(d.allowed(), d.remaining(), d.retryAfterMs());
    }
}
