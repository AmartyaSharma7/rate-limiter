package com.amartya.ratelimiter.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point (DONE).
 * Run: start `docker compose up -d` in the repo root, then run this class from IntelliJ.
 * Try:  curl -X POST localhost:8080/v1/check -H 'Content-Type: application/json' \
 *            -d '{"tenantId":"acme","resource":"orders","cost":1}'
 *
 * @EnableScheduling: needed for PolicyRegistry's periodic safety-net reload.
 * @ConfigurationPropertiesScan: binds the "limiter.*" block of application.yml to LimiterProperties.
 */
@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
public class LimiterServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LimiterServiceApplication.class, args);
    }
}
