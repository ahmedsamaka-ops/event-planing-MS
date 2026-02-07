package com.gestion.events.reservation.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class KafkaHealthIndicator implements HealthIndicator {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public Health health() {
        try {
            var metrics = kafkaTemplate.metrics();
            var producerMetrics = metrics.keySet().stream()
                    .filter(m -> m.tags().containsKey("client-id"))
                    .findFirst();
            
            if (producerMetrics.isPresent()) {
                return Health.up()
                        .withDetail("kafka", "Producer & Consumer")
                        .withDetail("status", "Connected")
                        .withDetail("metrics-available", metrics.size())
                        .build();
            } else {
                return Health.unknown()
                        .withDetail("kafka", "Producer & Consumer")
                        .withDetail("status", "No metrics available")
                        .build();
            }
        } catch (Exception e) {
            log.error("Kafka health check failed", e);
            return Health.down()
                    .withDetail("kafka", "Producer & Consumer")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
