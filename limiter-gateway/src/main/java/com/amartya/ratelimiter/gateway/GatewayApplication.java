package com.amartya.ratelimiter.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point (DONE). Runs on port 8090 (Netty, not Tomcat: Spring Cloud Gateway is reactive).
 * Learn: "Spring WebFlux", "event loop", "why blocking calls on a Netty thread are dangerous".
 */
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
