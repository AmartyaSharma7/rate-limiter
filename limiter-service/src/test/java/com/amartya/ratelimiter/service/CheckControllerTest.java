package com.amartya.ratelimiter.service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full-app test: real Postgres + real Redis in Docker, the whole Spring context, real HTTP.
 * @ServiceConnection (Spring Boot 3.1+) wires the containers' host/port into spring.datasource / spring.data.redis
 * automatically. Learn: "Spring Boot Testcontainers support", "@SpringBootTest(webEnvironment = RANDOM_PORT)".
 */
@Disabled("Enable after CheckController + ResilientRateLimiter work (day 8)")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "grpc.server.port=0")
@Import(CheckControllerTest.Containers.class)
class CheckControllerTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class Containers {
        @Bean
        @ServiceConnection
        PostgreSQLContainer<?> postgres() {
            return new PostgreSQLContainer<>(DockerImageName.parse("postgres:16"));
        }

        @Bean
        @ServiceConnection(name = "redis")
        GenericContainer<?> redis() {
            return new GenericContainer<>(DockerImageName.parse("redis:7")).withExposedPorts(6379);
        }
    }

    @Autowired
    TestRestTemplate http;

    @Test
    @SuppressWarnings("unchecked")
    void seededPolicyIsEnforced() {
        // acme/login is seeded (V2 migration) as SLIDING_WINDOW, 5 per minute.
        Map<String, Object> body = Map.of("tenantId", "acme", "resource", "login", "cost", 1);
        for (int i = 0; i < 5; i++) {
            Map<String, Object> r = http.postForObject("/v1/check", body, Map.class);
            assertThat(r.get("allowed")).isEqualTo(true);
        }
        Map<String, Object> sixth = http.postForObject("/v1/check", body, Map.class);
        assertThat(sixth.get("allowed")).isEqualTo(false);
    }

    @Test
    void badRequestIsRejected() {
        // TODO: post {"tenantId":"","resource":"x","cost":0} and assert HTTP 400 (Bean Validation)
    }

    @Test
    void policyChangeIsPickedUpWithoutRestart() {
        // TODO: PUT a new policy for acme/orders with capacity 1, wait briefly (pub/sub is async), then
        //       assert the 2nd check is denied. Learn: Awaitility (`await().atMost(...)`) instead of Thread.sleep.
    }
}
