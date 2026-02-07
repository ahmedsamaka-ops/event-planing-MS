package com.gestion.events.reservation.batch;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.exception.EventServiceUnavailableException;
import com.gestion.events.reservation.producer.ReservationEventPublisher;
import com.gestion.events.reservation.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.item.Chunk;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour ExpiredReservationsWriter.
 */
@ExtendWith(MockitoExtension.class)
class ExpiredReservationsWriterTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private EventServiceClient eventServiceClient;

    @Mock
    private ReservationEventPublisher eventPublisher;

    @InjectMocks
    private ExpiredReservationsWriter writer;

    private Reservation reservation1;
    private Reservation reservation2;

    @BeforeEach
    void setUp() {
        reservation1 = Reservation.builder()
                .id(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .eventId(1L)
                .nombrePlaces(2)
                .status(ReservationStatus.EXPIRED)
                .prixTotal(new BigDecimal("100.00"))
                .createdAt(LocalDateTime.now().minusHours(25))
                .build();

        reservation2 = Reservation.builder()
                .id(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .eventId(2L)
                .nombrePlaces(3)
                .status(ReservationStatus.EXPIRED)
                .prixTotal(new BigDecimal("150.00"))
                .createdAt(LocalDateTime.now().minusHours(30))
                .build();
    }

    @Test
    @DisplayName("Sauvegarde les réservations expirées")
    void write_SavesExpiredReservations() throws Exception {
        when(eventServiceClient.releaseSeats(anyLong(), anyInt())).thenReturn(true);

        Chunk<Reservation> chunk = new Chunk<>(Arrays.asList(reservation1, reservation2));
        writer.write(chunk);

        verify(reservationRepository, times(2)).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Libère les places pour chaque réservation")
    void write_ReleasesSeatsForEachReservation() throws Exception {
        when(eventServiceClient.releaseSeats(anyLong(), anyInt())).thenReturn(true);

        Chunk<Reservation> chunk = new Chunk<>(Arrays.asList(reservation1, reservation2));
        writer.write(chunk);

        verify(eventServiceClient).releaseSeats(1L, 2);
        verify(eventServiceClient).releaseSeats(2L, 3);
    }

    @Test
    @DisplayName("Publie l'événement d'expiration via Kafka")
    void write_PublishesExpirationEvent() throws Exception {
        when(eventServiceClient.releaseSeats(anyLong(), anyInt())).thenReturn(true);

        Chunk<Reservation> chunk = new Chunk<>(Arrays.asList(reservation1));
        writer.write(chunk);

        verify(eventPublisher).publishReservationExpired(
                eq(reservation1.getId()),
                eq(reservation1.getUserId()),
                eq(reservation1.getEventId()),
                eq(reservation1.getNombrePlaces()));
    }

    @Test
    @DisplayName("Continue le traitement même si la libération des places échoue")
    void write_ContinuesOnReleaseFailure() throws Exception {
        when(eventServiceClient.releaseSeats(anyLong(), anyInt()))
                .thenThrow(new EventServiceUnavailableException("Service down"));

        Chunk<Reservation> chunk = new Chunk<>(Arrays.asList(reservation1, reservation2));

        // Ne devrait pas lever d'exception
        assertDoesNotThrow(() -> writer.write(chunk));

        // Les réservations devraient quand même être sauvegardées
        verify(reservationRepository, times(2)).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Continue le traitement même si la publication Kafka échoue")
    void write_ContinuesOnKafkaFailure() throws Exception {
        when(eventServiceClient.releaseSeats(anyLong(), anyInt())).thenReturn(true);
        doThrow(new RuntimeException("Kafka error"))
                .when(eventPublisher).publishReservationExpired(any(), any(), any(), anyInt());

        Chunk<Reservation> chunk = new Chunk<>(Arrays.asList(reservation1, reservation2));

        // Ne devrait pas lever d'exception
        assertDoesNotThrow(() -> writer.write(chunk));
    }

    @Test
    @DisplayName("Traite un chunk vide sans erreur")
    void write_HandlesEmptyChunk() throws Exception {
        Chunk<Reservation> emptyChunk = new Chunk<>();

        assertDoesNotThrow(() -> writer.write(emptyChunk));

        verify(reservationRepository, never()).save(any());
        verify(eventServiceClient, never()).releaseSeats(anyLong(), anyInt());
    }

    @Test
    @DisplayName("Traite chaque réservation indépendamment")
    void write_ProcessesEachReservationIndependently() throws Exception {
        // La première libération réussit, la deuxième échoue
        when(eventServiceClient.releaseSeats(1L, 2)).thenReturn(true);
        when(eventServiceClient.releaseSeats(2L, 3))
                .thenThrow(new EventServiceUnavailableException("Service down"));

        Chunk<Reservation> chunk = new Chunk<>(Arrays.asList(reservation1, reservation2));
        writer.write(chunk);

        // Les deux réservations devraient être sauvegardées
        verify(reservationRepository, times(2)).save(any(Reservation.class));

        // Les deux événements Kafka devraient être publiés
        verify(eventPublisher, times(2)).publishReservationExpired(any(), any(), any(), anyInt());
    }
}
