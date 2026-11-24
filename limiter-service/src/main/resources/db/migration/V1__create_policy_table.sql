-- Flyway migration (DONE). Flyway runs files in version order on startup and records them in
-- flyway_schema_history. NEVER edit a migration that already ran: add V2__..., V3__... instead.
-- Learn: "database migrations", "why schema changes must be versioned".

CREATE TABLE rate_limit_policy (
    tenant_id       TEXT             NOT NULL,
    resource        TEXT             NOT NULL,
    algorithm       TEXT             NOT NULL CHECK (algorithm IN ('FIXED_WINDOW', 'TOKEN_BUCKET', 'SLIDING_WINDOW')),
    capacity        BIGINT           NOT NULL CHECK (capacity > 0),
    refill_per_sec  DOUBLE PRECISION NOT NULL DEFAULT 0,
    window_ms       BIGINT           NOT NULL DEFAULT 0,
    failure_mode    TEXT             NOT NULL DEFAULT 'FAIL_OPEN'
                                     CHECK (failure_mode IN ('FAIL_OPEN', 'FAIL_CLOSED', 'LOCAL_FALLBACK')),
    updated_at      TIMESTAMPTZ      NOT NULL DEFAULT now(),
    PRIMARY KEY (tenant_id, resource)
);
