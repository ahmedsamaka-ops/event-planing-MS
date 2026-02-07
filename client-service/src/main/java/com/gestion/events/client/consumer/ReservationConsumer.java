package com.gestion.events.client.consumer;

import com.gestion.events.client.entity.UserNotification.NotificationType;
import com.gestion.events.client.service.NotificationService;
import io.micrometer.observation.annotation.Observed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Consumer Kafka pour les événements de réservation.
 * Écoute les événements de création, confirmation, modification, annulation et expiration
 * pour notifier les clients.
 * 
 * Gestion d'erreurs:
 * - 3 tentatives de retry avec backoff de 2 secondes
 * - Envoi vers Dead Letter Topic après échec
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationConsumer {

    private final NotificationService notificationService;

    /**
     * Écoute les événements de création de réservation.
     */
    @KafkaListener(
            topics = {"reservation-notifications", "reservations.lifecycle"},
            groupId = "client-service-notifications",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Observed(name = "kafka.consume.reservation.event", contextualName = "consume-reservation-event")
    public void consumeReservationEvent(
            @Payload Map<String, Object> payload,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_KEY) String key,
            @Header(KafkaHeaders.OFFSET) long offset) {

        String eventType = (String) payload.get("eventType");
        
        log.info("📥 Received event [{}] from topic {} - Key: {}, Offset: {}", 
                eventType, topic, key, offset);
        log.debug("📦 Payload: {}", payload);

        try {
            switch (eventType) {
                case "RESERVATION_CREATED" -> handleReservationCreated(payload);
                case "RESERVATION_CONFIRMED" -> handleReservationConfirmed(payload);
                case "RESERVATION_MODIFIED" -> handleReservationModified(payload);
                case "RESERVATION_CANCELLED" -> handleReservationCancelled(payload);
                case "RESERVATION_EXPIRED" -> handleReservationExpired(payload);
                default -> log.warn("⚠️ Unknown event type: {}", eventType);
            }

            log.info("✅ Successfully processed event [{}] for key {}", eventType, key);

        } catch (Exception e) {
            log.error("❌ Error processing event [{}] - Key: {}, Error: {}", 
                    eventType, key, e.getMessage(), e);
            throw e; // Re-throw pour activer le retry mechanism
        }
    }

    /**
     * Gère l'événement de création de réservation.
     */
    private void handleReservationCreated(Map<String, Object> payload) {
        String reservationId = (String) payload.get("reservationId");
        String userId = (String) payload.get("userId");
        Integer nombrePlaces = (Integer) payload.get("nombrePlaces");

        log.info("📝 Processing RESERVATION_CREATED - ReservationId: {}, UserId: {}", 
                reservationId, userId);

        // Créer une notification pour l'utilisateur
        notificationService.createNotification(
                java.util.UUID.fromString(userId),
                "Réservation créée",
                String.format("Votre réservation de %d place(s) a été créée avec succès. " +
                        "ID: %s. En attente de confirmation.", nombrePlaces, reservationId),
                NotificationType.INFO
        );

        // TODO: Envoyer email de confirmation (intégration future)
        log.info("📧 [FUTURE] Email de création à envoyer pour userId: {}", userId);
    }

    /**
     * Gère l'événement de confirmation de réservation.
     */
    private void handleReservationConfirmed(Map<String, Object> payload) {
        String reservationId = (String) payload.get("reservationId");
        String userId = (String) payload.get("userId");
        Integer nombrePlaces = (Integer) payload.get("nombrePlaces");
        Object prixTotal = payload.get("prixTotal");

        log.info("✅ Processing RESERVATION_CONFIRMED - ReservationId: {}, UserId: {}", 
                reservationId, userId);

        // Créer une notification de confirmation
        notificationService.createNotification(
                java.util.UUID.fromString(userId),
                "Réservation confirmée",
                String.format("Votre réservation de %d place(s) est confirmée ! " +
                        "Montant: %s €. ID: %s", nombrePlaces, prixTotal, reservationId),
                NotificationType.SUCCESS
        );

        // TODO: Envoyer email avec billet (intégration future)
        log.info("📧 [FUTURE] Email de confirmation avec billet à envoyer pour userId: {}", userId);
        
        // TODO: Envoyer SMS de confirmation (intégration future)
        log.info("📱 [FUTURE] SMS de confirmation à envoyer pour userId: {}", userId);
    }

    /**
     * Gère l'événement de modification de réservation.
     */
    private void handleReservationModified(Map<String, Object> payload) {
        String reservationId = (String) payload.get("reservationId");
        String userId = (String) payload.get("userId");
        Integer ancienNombrePlaces = (Integer) payload.get("ancienNombrePlaces");
        Integer nouveauNombrePlaces = (Integer) payload.get("nouveauNombrePlaces");

        log.info("📝 Processing RESERVATION_MODIFIED - ReservationId: {}, UserId: {}", 
                reservationId, userId);

        // Créer une notification de modification
        notificationService.createNotification(
                java.util.UUID.fromString(userId),
                "Réservation modifiée",
                String.format("Votre réservation a été modifiée : %d → %d place(s). ID: %s",
                        ancienNombrePlaces, nouveauNombrePlaces, reservationId),
                NotificationType.INFO
        );

        // TODO: Envoyer email de modification (intégration future)
        log.info("📧 [FUTURE] Email de modification à envoyer pour userId: {}", userId);
    }

    /**
     * Gère l'événement d'annulation de réservation.
     */
    private void handleReservationCancelled(Map<String, Object> payload) {
        String reservationId = (String) payload.get("reservationId");
        String userId = (String) payload.get("userId");
        String reason = (String) payload.get("reason");
        Integer nombrePlacesLiberees = (Integer) payload.get("nombrePlacesLiberees");

        log.info("❌ Processing RESERVATION_CANCELLED - ReservationId: {}, UserId: {}, Reason: {}", 
                reservationId, userId, reason);

        // Créer une notification d'annulation
        String message = String.format("Votre réservation de %d place(s) a été annulée. " +
                "ID: %s. Raison: %s", nombrePlacesLiberees, reservationId, 
                reason != null ? reason : "Non spécifiée");

        notificationService.createNotification(
                java.util.UUID.fromString(userId),
                "Réservation annulée",
                message,
                NotificationType.WARNING
        );

        // TODO: Envoyer email d'annulation avec infos remboursement (intégration future)
        log.info("📧 [FUTURE] Email d'annulation à envoyer pour userId: {}", userId);
    }

    /**
     * Gère l'événement d'expiration de réservation.
     */
    private void handleReservationExpired(Map<String, Object> payload) {
        String reservationId = (String) payload.get("reservationId");
        String userId = (String) payload.get("userId");
        Integer nombrePlacesLiberees = (Integer) payload.get("nombrePlacesLiberees");

        log.info("⏰ Processing RESERVATION_EXPIRED - ReservationId: {}, UserId: {}", 
                reservationId, userId);

        // Créer une notification d'expiration
        notificationService.createNotification(
                java.util.UUID.fromString(userId),
                "Réservation expirée",
                String.format("Votre réservation de %d place(s) a expiré car elle n'a pas été " +
                        "confirmée dans les délais. ID: %s", nombrePlacesLiberees, reservationId),
                NotificationType.WARNING
        );

        // TODO: Envoyer email d'expiration (intégration future)
        log.info("📧 [FUTURE] Email d'expiration à envoyer pour userId: {}", userId);
    }

    /**
     * Consumer dédié pour le Dead Letter Topic.
     * Permet de traiter manuellement les messages en erreur.
     */
    @KafkaListener(
            topics = {"reservation-notifications.DLT", "reservations.lifecycle.DLT"},
            groupId = "client-service-dlt"
    )
    public void consumeDeadLetterTopic(
            @Payload Map<String, Object> payload,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(value = KafkaHeaders.EXCEPTION_MESSAGE, required = false) String errorMessage) {

        log.error("🔴 DLT Message received from {} - Error: {}", topic, errorMessage);
        log.error("🔴 DLT Payload: {}", payload);

        // TODO: Alerter l'équipe technique
        // TODO: Stocker dans une table pour retraitement manuel
    }
}
