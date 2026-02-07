package com.gestion.events.auth.config;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.aop.ObservedAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration avancée pour le tracing distribué.
 * 
 * Cette configuration active:
 * - L'annotation @Observed pour créer des spans automatiques
 * - La propagation des trace IDs dans les appels REST
 */
@Configuration
public class TracingConfig {

    /**
     * Active l'annotation @Observed pour le tracing automatique des méthodes.
     */
    @Bean
    public ObservedAspect observedAspect(ObservationRegistry observationRegistry) {
        return new ObservedAspect(observationRegistry);
    }
}
