package com.gestion.events.reservation.batch;

import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour ExpiredReservationsProcessor.
 */
@ExtendWith(MockitoExtension.class)
class ExpiredReservationsProcessorTest {

    @InjectMocks
    private ExpiredReservationsProcessor processor;

    private Reservation reservation;

    @BeforeEach
    void setUp() {
        reservation = Reservation.builder()
                .id(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .eventId(1L)
                .nombrePlaces(2)
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("100.00"))
                .createdAt(LocalDateTime.now().minusHours(25))
                .build();
    }

    @Test
    @DisplayName("Change le statut de PENDING à EXPIRED")
    void process_ChangesStatusToExpired() throws Exception {
        Reservation result = processor.process(reservation);

        assertNotNull(result);
        assertEquals(ReservationStatus.EXPIRED, result.getStatus());
    }

    @Test
    @DisplayName("Retourne la même réservation avec statut modifié")
    void process_ReturnsSameReservation() throws Exception {
        UUID originalId = reservation.getId();
        UUID originalUserId = reservation.getUserId();
        Long originalEventId = reservation.getEventId();

        Reservation result = processor.process(reservation);

        assertNotNull(result);
        assertEquals(originalId, result.getId());
        assertEquals(originalUserId, result.getUserId());
        assertEquals(originalEventId, result.getEventId());
    }

    @Test
    @DisplayName("Ignore les réservations déjà CONFIRMED")
    void process_IgnoresConfirmedReservations() throws Exception {
        reservation.setStatus(ReservationStatus.CONFIRMED);

        Reservation result = processor.process(reservation);

        assertNull(result);
    }

    @Test
    @DisplayName("Ignore les réservations déjà CANCELLED")
    void process_IgnoresCancelledReservations() throws Exception {
        reservation.setStatus(ReservationStatus.CANCELLED);

        Reservation result = processor.process(reservation);

        assertNull(result);
    }

    @Test
    @DisplayName("Ignore les réservations déjà EXPIRED")
    void process_IgnoresExpiredReservations() throws Exception {
        reservation.setStatus(ReservationStatus.EXPIRED);

        Reservation result = processor.process(reservation);

        assertNull(result);
    }

    @Test
    @DisplayName("Traite correctement une réservation PENDING")
    void process_ProcessesPendingReservation() throws Exception {
        assertEquals(ReservationStatus.PENDING, reservation.getStatus());

        Reservation result = processor.process(reservation);

        assertNotNull(result);
        assertEquals(ReservationStatus.EXPIRED, result.getStatus());
    }
}
