package com.gestion.events.reservation.consumer;

import com.gestion.events.reservation.dto.EventCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumer Kafka pour les événements du Service Event.
 * Écoute les créations et modifications d'événements.
 */
@Service
@Slf4j
public class EventConsumer {

    /**
     * Écoute les événements de création d'événement.
     */
    @KafkaListener(topics = "event-created", groupId = "reservation-service-group")
    public void consume(EventCreatedEvent event) {
        try {
            log.info("📥 Réception événement EVENT_CREATED - ID: {}, Titre: {}, Places disponibles: {}",
                    event.id(),
                    event.title(),
                    event.availableSeats());

            // Logique métier si nécessaire (ex: mise en cache locale des événements)

        } catch (Exception e) {
            log.error("❌ Erreur lors du traitement de l'événement EVENT_CREATED - ID: {}, Error: {}",
                    event.id(), e.getMessage(), e);
            // L'erreur sera gérée par le DefaultErrorHandler (retry + DLT)
            throw e; // Re-throw pour activer le retry mechanism
        }
    }

    /**
     * Écoute les événements de disponibilité des places.
     */
    @KafkaListener(topics = "availability-changed", groupId = "reservation-service-group")
    public void handleAvailabilityChanged(Object event) {
        try {
            log.info("📥 Réception événement AVAILABILITY_CHANGED: {}", event);

            // Peut être utilisé pour mettre à jour un cache local des disponibilités

        } catch (Exception e) {
            log.error("❌ Erreur lors du traitement de AVAILABILITY_CHANGED - Event: {}, Error: {}",
                    event, e.getMessage(), e);
            throw e; // Re-throw pour activer le retry mechanism
        }
    }
}
