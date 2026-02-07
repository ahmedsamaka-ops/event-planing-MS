package com.gestion.events.reservation.producer;

import com.gestion.events.reservation.dto.*;
import com.gestion.events.reservation.entity.ReservationStatus;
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
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour le ReservationEventPublisher.
 * Vérifie la publication correcte des événements Kafka.
 */
@ExtendWith(MockitoExtension.class)
class ReservationEventPublisherTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private ReservationEventPublisher eventPublisher;

    @Captor
    private ArgumentCaptor<String> topicCaptor;

    @Captor
    private ArgumentCaptor<String> keyCaptor;

    @Captor
    private ArgumentCaptor<Object> eventCaptor;

    private UUID reservationId;
    private UUID userId;
    private Long eventId;
    private ReservationResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        reservationId = UUID.randomUUID();
        userId = UUID.randomUUID();
        eventId = 1L;

        responseDTO = ReservationResponseDTO.builder()
                .id(reservationId)
                .userId(userId)
                .eventId(eventId)
                .nombrePlaces(2)
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("100.00"))
                .dateReservation(LocalDateTime.now())
                .build();

        // Mock le comportement de KafkaTemplate
        CompletableFuture<SendResult<String, Object>> future = new CompletableFuture<>();
        future.complete(mock(SendResult.class));
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(future);
    }

    @Nested
    @DisplayName("Tests de publication RESERVATION_CREATED")
    class ReservationCreatedTests {

        @Test
        @DisplayName("Publie sur les deux topics avec les bonnes données")
        void publishReservationCreated_Success() {
            eventPublisher.publishReservationCreated(responseDTO);

            // Vérifie que send a été appelé 2 fois (2 topics)
            verify(kafkaTemplate, times(2)).send(topicCaptor.capture(), keyCaptor.capture(), eventCaptor.capture());

            // Vérifie les topics
            assertTrue(topicCaptor.getAllValues().contains("reservation-events"));
            assertTrue(topicCaptor.getAllValues().contains("reservation-notifications"));

            // Vérifie les clés
            assertTrue(keyCaptor.getAllValues().contains(reservationId.toString()));
            assertTrue(keyCaptor.getAllValues().contains(userId.toString()));

            // Vérifie l'événement
            Object capturedEvent = eventCaptor.getAllValues().get(0);
            assertInstanceOf(ReservationCreatedEvent.class, capturedEvent);
            ReservationCreatedEvent event = (ReservationCreatedEvent) capturedEvent;
            assertEquals(reservationId, event.getReservationId());
            assertEquals(userId, event.getUserId());
            assertEquals(eventId, event.getEventId());
            assertEquals(2, event.getNombrePlaces());
            assertEquals("RESERVATION_CREATED", event.getEventType());
        }
    }

    @Nested
    @DisplayName("Tests de publication RESERVATION_CONFIRMED")
    class ReservationConfirmedTests {

        @Test
        @DisplayName("Publie l'événement de confirmation")
        void publishReservationConfirmed_Success() {
            responseDTO.setStatus(ReservationStatus.CONFIRMED);

            eventPublisher.publishReservationConfirmed(responseDTO);

            verify(kafkaTemplate, times(2)).send(topicCaptor.capture(), keyCaptor.capture(), eventCaptor.capture());

            Object capturedEvent = eventCaptor.getAllValues().get(0);
            assertInstanceOf(ReservationConfirmedEvent.class, capturedEvent);
            ReservationConfirmedEvent event = (ReservationConfirmedEvent) capturedEvent;
            assertEquals("CONFIRMED", event.getStatus());
            assertEquals("RESERVATION_CONFIRMED", event.getEventType());
        }
    }

    @Nested
    @DisplayName("Tests de publication RESERVATION_MODIFIED")
    class ReservationModifiedTests {

        @Test
        @DisplayName("Publie l'événement de modification avec les anciennes et nouvelles valeurs")
        void publishReservationModified_Success() {
            eventPublisher.publishReservationModified(
                    reservationId, userId, eventId, 2, 4, "PENDING");

            verify(kafkaTemplate, times(2)).send(topicCaptor.capture(), keyCaptor.capture(), eventCaptor.capture());

            Object capturedEvent = eventCaptor.getAllValues().get(0);
            assertInstanceOf(ReservationModifiedEvent.class, capturedEvent);
            ReservationModifiedEvent event = (ReservationModifiedEvent) capturedEvent;
            assertEquals(2, event.getAncienNombrePlaces());
            assertEquals(4, event.getNouveauNombrePlaces());
            assertEquals("RESERVATION_MODIFIED", event.getEventType());
        }
    }

    @Nested
    @DisplayName("Tests de publication RESERVATION_CANCELLED")
    class ReservationCancelledTests {

        @Test
        @DisplayName("Publie l'événement d'annulation avec la raison")
        void publishReservationCancelled_Success() {
            String reason = "Changement de plans";

            eventPublisher.publishReservationCancelled(
                    reservationId, userId, eventId, 2, reason);

            verify(kafkaTemplate, times(2)).send(topicCaptor.capture(), keyCaptor.capture(), eventCaptor.capture());

            Object capturedEvent = eventCaptor.getAllValues().get(0);
            assertInstanceOf(ReservationCancelledEvent.class, capturedEvent);
            ReservationCancelledEvent event = (ReservationCancelledEvent) capturedEvent;
            assertEquals(reason, event.getReason());
            assertEquals(2, event.getNombrePlacesLiberees());
            assertEquals("RESERVATION_CANCELLED", event.getEventType());
        }
    }

    @Nested
    @DisplayName("Tests de publication RESERVATION_EXPIRED")
    class ReservationExpiredTests {

        @Test
        @DisplayName("Publie l'événement d'expiration")
        void publishReservationExpired_Success() {
            eventPublisher.publishReservationExpired(reservationId, userId, eventId, 2);

            verify(kafkaTemplate, times(2)).send(topicCaptor.capture(), keyCaptor.capture(), eventCaptor.capture());

            Object capturedEvent = eventCaptor.getAllValues().get(0);
            assertInstanceOf(ReservationExpiredEvent.class, capturedEvent);
            ReservationExpiredEvent event = (ReservationExpiredEvent) capturedEvent;
            assertEquals(2, event.getNombrePlacesLiberees());
            assertEquals("RESERVATION_EXPIRED", event.getEventType());
        }
    }

    @Nested
    @DisplayName("Tests de gestion d'erreurs")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Gère l'échec d'envoi Kafka gracieusement")
        void handleKafkaFailure() {
            CompletableFuture<SendResult<String, Object>> failedFuture = new CompletableFuture<>();
            failedFuture.completeExceptionally(new RuntimeException("Kafka unavailable"));
            when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(failedFuture);

            // Ne devrait pas lever d'exception car l'erreur est gérée dans le callback
            assertDoesNotThrow(() -> eventPublisher.publishReservationCreated(responseDTO));
        }

        @Test
        @DisplayName("Propage l'exception si send() échoue immédiatement")
        void propagateExceptionOnImmediateFailure() {
            when(kafkaTemplate.send(anyString(), anyString(), any()))
                    .thenThrow(new RuntimeException("Connection refused"));

            assertThrows(RuntimeException.class, 
                    () -> eventPublisher.publishReservationCreated(responseDTO));
        }
    }

    @Nested
    @DisplayName("Tests des timestamps")
    class TimestampTests {

        @Test
        @DisplayName("Les événements contiennent un timestamp")
        void eventsContainTimestamp() {
            eventPublisher.publishReservationCreated(responseDTO);

            verify(kafkaTemplate, atLeastOnce()).send(anyString(), anyString(), eventCaptor.capture());

            ReservationCreatedEvent event = (ReservationCreatedEvent) eventCaptor.getValue();
            assertNotNull(event.getTimestamp());
            assertTrue(event.getTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
        }
    }
}
