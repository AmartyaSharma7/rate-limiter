package com.amartya.ratelimiter.core;

/**
 * Which counting strategy a {@link Policy} uses.
 *
 * <h2>Learn first (day 1)</h2>
 * Read about all five classic algorithms and be able to draw each on a whiteboard:
 * <ul>
 *   <li><b>Fixed window</b>: count per clock minute. Simple, but allows 2x the limit at the boundary
 *       (100 requests at 12:00:59 + 100 at 12:01:00).</li>
 *   <li><b>Sliding window log</b>: remember a timestamp per request, count the last N ms. Exact, but memory grows with traffic.</li>
 *   <li><b>Sliding window counter</b>: weighted mix of current + previous window. Cheap approximation.</li>
 *   <li><b>Token bucket</b>: bucket holds up to C tokens, refills at R/sec, each request takes one. Allows bursts. Industry default.</li>
 *   <li><b>Leaky bucket</b>: requests drain from a queue at a fixed rate. Smooth output, adds latency.</li>
 * </ul>
 * We implement TOKEN_BUCKET and SLIDING_WINDOW (the log variant). FIXED_WINDOW exists only for the
 * day-1 learning exercise in {@link FixedWindowRateLimiter}.
 *
 * Reference: Alex Xu, "System Design Interview Vol. 1", rate limiter chapter.
 */
public enum Algorithm {
    FIXED_WINDOW,
    TOKEN_BUCKET,
    SLIDING_WINDOW
}
