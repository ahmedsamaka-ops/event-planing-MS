package com.gestion.events.client.consumer;

import com.gestion.events.client.dto.ReservationConfirmedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumer Kafka pour les événements de réservation.
 * Écoute les confirmations de réservation pour notifier les clients.
 */
@Service
public class ReservationConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReservationConsumer.class);

    /**
     * Écoute les événements de confirmation de réservation.
     * En cas d'erreur, le DefaultErrorHandler effectuera 3 tentatives de retry
     * avant d'envoyer le message vers le Dead Letter Topic.
     */
    @KafkaListener(topics = "reservations.lifecycle", groupId = "client-service-group")
    public void consume(ReservationConfirmedEvent event) {
        try {
            LOGGER.info(String.format("📥 Consumed reservation confirmed -> %s", event));

            // Logic to notify client (email, push notification, etc.)
            // TODO: Implement notification logic

        } catch (Exception e) {
            LOGGER.error(String.format("❌ Error processing reservation - Event: %s, Error: %s",
                    event, e.getMessage()), e);
            // L'erreur sera gérée par le DefaultErrorHandler (retry + DLT)
            throw e; // Re-throw pour activer le retry mechanism
        }
    }
}
