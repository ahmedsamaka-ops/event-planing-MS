package com.gestion.events.reservation.config;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.aop.ObservedAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

/**
 * Configuration avancée pour le tracing distribué.
 * 
 * Cette configuration active:
 * - L'annotation @Observed pour créer des spans automatiques
 * - La propagation des trace IDs dans Kafka
 * - L'instrumentation des appels REST
 */
@Configuration
public class TracingConfig {

    /**
     * Active l'annotation @Observed pour le tracing automatique des méthodes.
     * Permet de créer des spans personnalisés avec @Observed(name="...",
     * contextualName="...")
     */
    @Bean
    public ObservedAspect observedAspect(ObservationRegistry observationRegistry) {
        return new ObservedAspect(observationRegistry);
    }

    /**
     * Configure KafkaTemplate avec propagation automatique des trace IDs.
     * Les headers Kafka incluront automatiquement traceparent et tracestate.
     */
    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(
            ProducerFactory<String, Object> producerFactory,
            ObservationRegistry observationRegistry) {
        KafkaTemplate<String, Object> template = new KafkaTemplate<>(producerFactory);
        template.setObservationEnabled(true);
        return template;
    }
}
