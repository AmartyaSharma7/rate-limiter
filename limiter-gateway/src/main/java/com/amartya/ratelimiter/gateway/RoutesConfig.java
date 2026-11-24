package com.amartya.ratelimiter.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Routes (DONE): /api/** -> downstream, with your rate-limit filter applied.
 * Routes are defined in Java (not YAML) so the filter's Config is type-checked.
 *
 * Try: for i in $(seq 1 30); do curl -s -o /dev/null -w "%{http_code}\n" -H 'X-Tenant-Id: acme' localhost:8090/api/actuator/health; done
 * Once your filter works you should see 200s, then 429s.
 */
@Configuration
public class RoutesConfig {

    @Bean
    RouteLocator routes(RouteLocatorBuilder builder,
                        TenantRateLimitGatewayFilterFactory rateLimit,
                        @Value("${demo.downstream-uri}") String downstreamUri) {
        return builder.routes()
                .route("demo-api", r -> r.path("/api/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .filter(rateLimit.apply(new TenantRateLimitGatewayFilterFactory.Config("demo-api", 20, 5))))
                        .uri(downstreamUri))
                .build();
    }
}
