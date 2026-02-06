package com.eventsystem.gateway.config;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.aop.ObservedAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for distributed tracing and correlation IDs in API Gateway.
 * Micrometer provides automatic trace_id and span_id generation for reactive applications.
 */
@Configuration
public class TracingConfig {

    /**
     * Enable @Observed annotation for automatic tracing
     */
    @Bean
    public ObservedAspect observedAspect(ObservationRegistry observationRegistry) {
        return new ObservedAspect(observationRegistry);
    }
}
