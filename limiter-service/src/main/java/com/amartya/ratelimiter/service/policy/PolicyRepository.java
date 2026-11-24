package com.amartya.ratelimiter.service.policy;

import com.amartya.ratelimiter.core.Algorithm;
import com.amartya.ratelimiter.core.FailureMode;
import com.amartya.ratelimiter.core.Policy;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * DAY 7: reads/writes the rate_limit_policy table with Spring's JdbcClient (plain SQL, no JPA).
 *
 * Why plain SQL here? The table is tiny and we want exact control, e.g. an UPSERT:
 *   INSERT ... ON CONFLICT (tenant_id, resource) DO UPDATE SET ...
 * Learn: "JdbcClient", "Postgres ON CONFLICT (upsert)", "named parameters".
 */
@Repository
public class PolicyRepository {

    private final JdbcClient jdbc;

    public PolicyRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Policy> findAll() {
        // DONE (example for you to copy in the other methods):
        return jdbc.sql("SELECT * FROM rate_limit_policy")
                .query(this::mapRow)
                .list();
    }

    public void upsert(Policy p) {
        // TODO: write the INSERT ... ON CONFLICT (tenant_id, resource) DO UPDATE SET algorithm = EXCLUDED.algorithm, ...
        //       Use .param("tenantId", p.tenantId()) etc. and .update().
        //       Don't forget updated_at = now() in the UPDATE part.
        throw new UnsupportedOperationException("TODO: PolicyRepository.upsert");
    }

    public void delete(String tenantId, String resource) {
        // TODO: DELETE FROM rate_limit_policy WHERE tenant_id = :tenantId AND resource = :resource
        throw new UnsupportedOperationException("TODO: PolicyRepository.delete");
    }

    private Policy mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Policy(
                rs.getString("tenant_id"),
                rs.getString("resource"),
                Algorithm.valueOf(rs.getString("algorithm")),
                rs.getLong("capacity"),
                rs.getDouble("refill_per_sec"),
                rs.getLong("window_ms"),
                FailureMode.valueOf(rs.getString("failure_mode")));
    }
}
