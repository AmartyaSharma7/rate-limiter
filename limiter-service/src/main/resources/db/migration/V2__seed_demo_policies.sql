-- Demo data so you can try the API immediately.
INSERT INTO rate_limit_policy (tenant_id, resource, algorithm, capacity, refill_per_sec, window_ms, failure_mode)
VALUES ('acme',   'orders', 'TOKEN_BUCKET',   100, 10, 0,     'FAIL_OPEN'),
       ('acme',   'login',  'SLIDING_WINDOW', 5,   0,  60000, 'FAIL_CLOSED'),
       ('globex', 'orders', 'TOKEN_BUCKET',   20,  2,  0,     'LOCAL_FALLBACK');
