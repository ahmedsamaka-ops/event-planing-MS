package com.gestion.events.client.consumer;

import com.gestion.events.client.entity.UserNotification.NotificationType;
import com.gestion.events.client.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour le ReservationConsumer.
 * Vérifie le traitement correct des événements Kafka de réservation.
 */
@ExtendWith(MockitoExtension.class)
class ReservationConsumerTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ReservationConsumer reservationConsumer;

    @Captor
    private ArgumentCaptor<UUID> userIdCaptor;

    @Captor
    private ArgumentCaptor<String> titleCaptor;

    @Captor
    private ArgumentCaptor<String> messageCaptor;

    @Captor
    private ArgumentCaptor<NotificationType> typeCaptor;

    private UUID reservationId;
    private UUID userId;
    private Long eventId;

    @BeforeEach
    void setUp() {
        reservationId = UUID.randomUUID();
        userId = UUID.randomUUID();
        eventId = 1L;
    }

    @Nested
    @DisplayName("Tests RESERVATION_CREATED")
    class ReservationCreatedTests {

        @Test
        @DisplayName("Crée une notification INFO pour l'utilisateur")
        void handleReservationCreated_CreatesNotification() {
            Map<String, Object> payload = createPayload("RESERVATION_CREATED");
            payload.put("nombrePlaces", 2);
            payload.put("prixTotal", new BigDecimal("100.00"));

            reservationConsumer.consumeReservationEvent(
                    payload, "reservation-notifications", reservationId.toString(), 0L);

            verify(notificationService).createNotification(
                    userIdCaptor.capture(),
                    titleCaptor.capture(),
                    messageCaptor.capture(),
                    typeCaptor.capture()
            );

            assertEquals(userId, userIdCaptor.getValue());
            assertEquals("Réservation créée", titleCaptor.getValue());
            assertTrue(messageCaptor.getValue().contains("2 place(s)"));
            assertEquals(NotificationType.INFO, typeCaptor.getValue());
        }
    }

    @Nested
    @DisplayName("Tests RESERVATION_CONFIRMED")
    class ReservationConfirmedTests {

        @Test
        @DisplayName("Crée une notification SUCCESS pour l'utilisateur")
        void handleReservationConfirmed_CreatesSuccessNotification() {
            Map<String, Object> payload = createPayload("RESERVATION_CONFIRMED");
            payload.put("nombrePlaces", 2);
            payload.put("prixTotal", "100.00");

            reservationConsumer.consumeReservationEvent(
                    payload, "reservation-notifications", reservationId.toString(), 0L);

            verify(notificationService).createNotification(
                    userIdCaptor.capture(),
                    titleCaptor.capture(),
                    messageCaptor.capture(),
                    typeCaptor.capture()
            );

            assertEquals(userId, userIdCaptor.getValue());
            assertEquals("Réservation confirmée", titleCaptor.getValue());
            assertTrue(messageCaptor.getValue().contains("confirmée"));
            assertEquals(NotificationType.SUCCESS, typeCaptor.getValue());
        }
    }

    @Nested
    @DisplayName("Tests RESERVATION_MODIFIED")
    class ReservationModifiedTests {

        @Test
        @DisplayName("Crée une notification avec les anciennes et nouvelles valeurs")
        void handleReservationModified_CreatesNotificationWithChanges() {
            Map<String, Object> payload = createPayload("RESERVATION_MODIFIED");
            payload.put("ancienNombrePlaces", 2);
            payload.put("nouveauNombrePlaces", 4);

            reservationConsumer.consumeReservationEvent(
                    payload, "reservation-notifications", reservationId.toString(), 0L);

            verify(notificationService).createNotification(
                    userIdCaptor.capture(),
                    titleCaptor.capture(),
                    messageCaptor.capture(),
                    typeCaptor.capture()
            );

            assertEquals("Réservation modifiée", titleCaptor.getValue());
            assertTrue(messageCaptor.getValue().contains("2 → 4"));
            assertEquals(NotificationType.INFO, typeCaptor.getValue());
        }
    }

    @Nested
    @DisplayName("Tests RESERVATION_CANCELLED")
    class ReservationCancelledTests {

        @Test
        @DisplayName("Crée une notification WARNING avec la raison")
        void handleReservationCancelled_CreatesWarningNotification() {
            Map<String, Object> payload = createPayload("RESERVATION_CANCELLED");
            payload.put("nombrePlacesLiberees", 2);
            payload.put("reason", "Changement de plans");

            reservationConsumer.consumeReservationEvent(
                    payload, "reservation-notifications", reservationId.toString(), 0L);

            verify(notificationService).createNotification(
                    userIdCaptor.capture(),
                    titleCaptor.capture(),
                    messageCaptor.capture(),
                    typeCaptor.capture()
            );

            assertEquals("Réservation annulée", titleCaptor.getValue());
            assertTrue(messageCaptor.getValue().contains("Changement de plans"));
            assertEquals(NotificationType.WARNING, typeCaptor.getValue());
        }

        @Test
        @DisplayName("Gère la raison null")
        void handleReservationCancelled_HandlesNullReason() {
            Map<String, Object> payload = createPayload("RESERVATION_CANCELLED");
            payload.put("nombrePlacesLiberees", 2);
            payload.put("reason", null);

            reservationConsumer.consumeReservationEvent(
                    payload, "reservation-notifications", reservationId.toString(), 0L);

            verify(notificationService).createNotification(
                    any(), any(), messageCaptor.capture(), any()
            );

            assertTrue(messageCaptor.getValue().contains("Non spécifiée"));
        }
    }

    @Nested
    @DisplayName("Tests RESERVATION_EXPIRED")
    class ReservationExpiredTests {

        @Test
        @DisplayName("Crée une notification WARNING pour expiration")
        void handleReservationExpired_CreatesWarningNotification() {
            Map<String, Object> payload = createPayload("RESERVATION_EXPIRED");
            payload.put("nombrePlacesLiberees", 2);

            reservationConsumer.consumeReservationEvent(
                    payload, "reservation-notifications", reservationId.toString(), 0L);

            verify(notificationService).createNotification(
                    userIdCaptor.capture(),
                    titleCaptor.capture(),
                    messageCaptor.capture(),
                    typeCaptor.capture()
            );

            assertEquals("Réservation expirée", titleCaptor.getValue());
            assertTrue(messageCaptor.getValue().contains("expiré"));
            assertEquals(NotificationType.WARNING, typeCaptor.getValue());
        }
    }

    @Nested
    @DisplayName("Tests de gestion d'erreurs")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Propage l'exception pour activer le retry")
        void propagatesExceptionForRetry() {
            Map<String, Object> payload = createPayload("RESERVATION_CREATED");
            payload.put("nombrePlaces", 2);

            doThrow(new RuntimeException("Database error"))
                    .when(notificationService).createNotification(any(), any(), any(), any());

            assertThrows(RuntimeException.class, () ->
                    reservationConsumer.consumeReservationEvent(
                            payload, "reservation-notifications", reservationId.toString(), 0L));
        }

        @Test
        @DisplayName("Gère les types d'événements inconnus sans erreur")
        void handlesUnknownEventType() {
            Map<String, Object> payload = createPayload("UNKNOWN_EVENT");

            // Ne devrait pas lever d'exception
            assertDoesNotThrow(() ->
                    reservationConsumer.consumeReservationEvent(
                            payload, "reservation-notifications", reservationId.toString(), 0L));

            // Pas de notification créée
            verify(notificationService, never()).createNotification(any(), any(), any(), any());
        }
    }

    @Nested
    @DisplayName("Tests du Dead Letter Topic consumer")
    class DeadLetterTopicTests {

        @Test
        @DisplayName("Log les messages DLT sans erreur")
        void consumeDeadLetterTopic_LogsMessage() {
            Map<String, Object> payload = createPayload("RESERVATION_CREATED");

            // Ne devrait pas lever d'exception
            assertDoesNotThrow(() ->
                    reservationConsumer.consumeDeadLetterTopic(
                            payload, "reservation-notifications.DLT", "Original error message"));
        }
    }

    /**
     * Crée un payload de test avec les champs communs.
     */
    private Map<String, Object> createPayload(String eventType) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("reservationId", reservationId.toString());
        payload.put("userId", userId.toString());
        payload.put("eventId", eventId);
        payload.put("eventType", eventType);
        payload.put("timestamp", LocalDateTime.now().toString());
        return payload;
    }
}
