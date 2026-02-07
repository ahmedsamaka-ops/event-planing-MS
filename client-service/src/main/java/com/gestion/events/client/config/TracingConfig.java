package com.gestion.events.client.config;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.aop.ObservedAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;

/**
 * Configuration avancée pour le tracing distribué.
 * 
 * Cette configuration active:
 * - L'annotation @Observed pour créer des spans automatiques
 * - La propagation des trace IDs dans Kafka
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

    /**
     * Configure le listener Kafka avec observation pour le tracing des messages consommés.
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> tracedKafkaListenerContainerFactory(
            ConsumerFactory<String, Object> consumerFactory,
            ObservationRegistry observationRegistry) {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory = 
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.getContainerProperties().setObservationEnabled(true);
        return factory;
    }
}
