package com.gestion.events.reservation.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Configuration des topics Kafka pour les événements de réservation.
 */
@Configuration
public class KafkaTopicConfig {

    /**
     * Topic principal pour tous les événements de réservation.
     * Utilisé pour la communication inter-services.
     */
    @Bean
    public NewTopic reservationEventsTopic() {
        return TopicBuilder.name("reservation-events")
                .partitions(3)
                .replicas(1)
                .build();
    }

    /**
     * Topic pour les notifications utilisateur.
     * Le client-service écoute ce topic pour envoyer des notifications.
     */
    @Bean
    public NewTopic reservationNotificationsTopic() {
        return TopicBuilder.name("reservation-notifications")
                .partitions(3)
                .replicas(1)
                .build();
    }

    /**
     * Topic pour le cycle de vie des réservations (legacy).
     */
    @Bean
    public NewTopic reservationsLifecycleTopic() {
        return TopicBuilder.name("reservations.lifecycle")
                .partitions(3)
                .replicas(1)
                .build();
    }

    /**
     * Dead Letter Topic pour les messages en erreur.
     */
    @Bean
    public NewTopic reservationEventsDLT() {
        return TopicBuilder.name("reservation-events.DLT")
                .partitions(1)
                .replicas(1)
                .build();
    }

    /**
     * Dead Letter Topic pour les notifications en erreur.
     */
    @Bean
    public NewTopic reservationNotificationsDLT() {
        return TopicBuilder.name("reservation-notifications.DLT")
                .partitions(1)
                .replicas(1)
                .build();
    }
}
