package com.amartya.ratelimiter.core;

/**
 * What to do when Redis is slow or down and we cannot get a real answer.
 *
 * <h2>Why this matters (interview favourite)</h2>
 * A rate limiter sits in front of EVERY request. If it fails hard, your whole API is down.
 * So each policy chooses its own trade-off:
 * <ul>
 *   <li>FAIL_OPEN  - allow everything. Availability first. Good for normal read APIs.</li>
 *   <li>FAIL_CLOSED - deny everything. Safety first. Good for login / OTP / payments where abuse is costly.</li>
 *   <li>LOCAL_FALLBACK - each instance enforces capacity / N in memory ({@link LocalTokenBucket}).
 *       Approximate, but keeps some protection without Redis.</li>
 * </ul>
 * Used by ResilientRateLimiter in limiter-service.
 */
public enum FailureMode {
    FAIL_OPEN,
    FAIL_CLOSED,
    LOCAL_FALLBACK
}
