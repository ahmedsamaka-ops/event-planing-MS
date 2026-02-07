package com.gestion.events.reservation.producer;

import com.gestion.events.reservation.dto.*;
import io.micrometer.observation.annotation.Observed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Publisher pour les événements de réservation via Kafka.
 * Gère la publication des événements de création, modification, annulation et
 * expiration.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationEventPublisher {

    private static final String TOPIC_RESERVATION_EVENTS = "reservation-events";
    private static final String TOPIC_RESERVATION_NOTIFICATIONS = "reservation-notifications";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publie un événement de création de réservation.
     */
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 1000))
    @Observed(name = "kafka.publish.reservation.created", contextualName = "publish-reservation-created")
    public void publishReservationCreated(ReservationResponseDTO reservation) {
        ReservationCreatedEvent event = ReservationCreatedEvent.from(reservation);

        log.info("📤 Publication événement RESERVATION_CREATED pour réservation {}", reservation.getId());

        sendEvent(TOPIC_RESERVATION_EVENTS, reservation.getId().toString(), event);
        sendEvent(TOPIC_RESERVATION_NOTIFICATIONS, reservation.getUserId().toString(), event);
    }

    /**
     * Publie un événement de confirmation de réservation.
     */
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 1000))
    @Observed(name = "kafka.publish.reservation.confirmed", contextualName = "publish-reservation-confirmed")
    public void publishReservationConfirmed(ReservationResponseDTO reservation) {
        ReservationConfirmedEvent event = ReservationConfirmedEvent.builder()
                .reservationId(reservation.getId())
                .userId(reservation.getUserId())
                .eventId(reservation.getEventId())
                .nombrePlaces(reservation.getNombrePlaces())
                .prixTotal(reservation.getPrixTotal())
                .status("CONFIRMED")
                .timestamp(java.time.LocalDateTime.now())
                .eventType("RESERVATION_CONFIRMED")
                .build();

        log.info("📤 Publication événement RESERVATION_CONFIRMED pour réservation {}", reservation.getId());

        sendEvent(TOPIC_RESERVATION_EVENTS, reservation.getId().toString(), event);
        sendEvent(TOPIC_RESERVATION_NOTIFICATIONS, reservation.getUserId().toString(), event);
    }

    /**
     * Publie un événement de modification de réservation.
     */
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 1000))
    @Observed(name = "kafka.publish.reservation.modified", contextualName = "publish-reservation-modified")
    public void publishReservationModified(
            UUID reservationId,
            UUID userId,
            Long eventId,
            Integer ancienNombrePlaces,
            Integer nouveauNombrePlaces,
            String status) {

        ReservationModifiedEvent event = ReservationModifiedEvent.create(
                reservationId, userId, eventId, ancienNombrePlaces, nouveauNombrePlaces, status);

        log.info("📤 Publication événement RESERVATION_MODIFIED pour réservation {}", reservationId);

        sendEvent(TOPIC_RESERVATION_EVENTS, reservationId.toString(), event);
        sendEvent(TOPIC_RESERVATION_NOTIFICATIONS, userId.toString(), event);
    }

    /**
     * Publie un événement d'annulation de réservation.
     */
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 1000))
    @Observed(name = "kafka.publish.reservation.cancelled", contextualName = "publish-reservation-cancelled")
    public void publishReservationCancelled(
            UUID reservationId,
            UUID userId,
            Long eventId,
            Integer nombrePlacesLiberees,
            String reason) {

        ReservationCancelledEvent event = ReservationCancelledEvent.create(
                reservationId, userId, eventId, nombrePlacesLiberees, reason);

        log.info("📤 Publication événement RESERVATION_CANCELLED pour réservation {}", reservationId);

        sendEvent(TOPIC_RESERVATION_EVENTS, reservationId.toString(), event);
        sendEvent(TOPIC_RESERVATION_NOTIFICATIONS, userId.toString(), event);
    }

    /**
     * Publie un événement d'expiration de réservation.
     */
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 1000))
    @Observed(name = "kafka.publish.reservation.expired", contextualName = "publish-reservation-expired")
    public void publishReservationExpired(
            UUID reservationId,
            UUID userId,
            Long eventId,
            Integer nombrePlacesLiberees) {

        ReservationExpiredEvent event = ReservationExpiredEvent.create(
                reservationId, userId, eventId, nombrePlacesLiberees);

        log.info("📤 Publication événement RESERVATION_EXPIRED pour réservation {}", reservationId);

        sendEvent(TOPIC_RESERVATION_EVENTS, reservationId.toString(), event);
        sendEvent(TOPIC_RESERVATION_NOTIFICATIONS, userId.toString(), event);
    }

    /**
     * Envoie un événement sur un topic Kafka avec gestion des erreurs.
     */
    private void sendEvent(String topic, String key, Object event) {
        try {
            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, key, event);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("❌ Échec de l'envoi de l'événement sur le topic {}: {}", topic, ex.getMessage());
                } else {
                    log.debug("✅ Événement envoyé avec succès sur le topic {} - Partition: {}, Offset: {}",
                            topic,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                }
            });
        } catch (Exception ex) {
            log.error("❌ Erreur lors de l'envoi de l'événement: {}", ex.getMessage());
            throw ex;
        }
    }
}
