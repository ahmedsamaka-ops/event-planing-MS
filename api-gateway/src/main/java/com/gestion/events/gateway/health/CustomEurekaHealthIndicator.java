package com.gestion.events.gateway.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;

@Component("customEurekaHealthIndicator")
@Slf4j
@RequiredArgsConstructor
public class CustomEurekaHealthIndicator implements HealthIndicator {

    private final DiscoveryClient discoveryClient;

    @Override
    public Health health() {
        try {
            var services = discoveryClient.getServices();

            return Health.up()
                    .withDetail("eureka", "Connected")
                    .withDetail("registered-services", services.size())
                    .withDetail("services", services)
                    .build();
        } catch (Exception e) {
            log.error("Eureka health check failed", e);
            return Health.down()
                    .withDetail("eureka", "Disconnected")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
