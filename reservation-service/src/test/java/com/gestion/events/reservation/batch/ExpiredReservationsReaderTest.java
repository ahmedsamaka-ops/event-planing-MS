package com.gestion.events.reservation.batch;

import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour ExpiredReservationsReader.
 */
@ExtendWith(MockitoExtension.class)
class ExpiredReservationsReaderTest {

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ExpiredReservationsReader reader;

    private Reservation reservation1;
    private Reservation reservation2;

    @BeforeEach
    void setUp() {
        reader.reset();

        reservation1 = Reservation.builder()
                .id(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .eventId(1L)
                .nombrePlaces(2)
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("100.00"))
                .createdAt(LocalDateTime.now().minusHours(25))
                .build();

        reservation2 = Reservation.builder()
                .id(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .eventId(2L)
                .nombrePlaces(3)
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("150.00"))
                .createdAt(LocalDateTime.now().minusHours(30))
                .build();
    }

    @Test
    @DisplayName("Lit les réservations expirées une par une")
    void read_ReturnsExpiredReservationsOneByOne() throws Exception {
        List<Reservation> expiredReservations = Arrays.asList(reservation1, reservation2);
        when(reservationRepository.findPendingReservationsCreatedBefore(
                eq(ReservationStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(expiredReservations);

        // Première lecture
        Reservation first = reader.read();
        assertNotNull(first);
        assertEquals(reservation1.getId(), first.getId());

        // Deuxième lecture
        Reservation second = reader.read();
        assertNotNull(second);
        assertEquals(reservation2.getId(), second.getId());

        // Troisième lecture - devrait retourner null
        Reservation third = reader.read();
        assertNull(third);
    }

    @Test
    @DisplayName("Retourne null si aucune réservation expirée")
    void read_ReturnsNullWhenNoExpiredReservations() throws Exception {
        when(reservationRepository.findPendingReservationsCreatedBefore(
                eq(ReservationStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        Reservation result = reader.read();

        assertNull(result);
    }

    @Test
    @DisplayName("Initialise le reader une seule fois par exécution")
    void read_InitializesOnlyOnce() throws Exception {
        List<Reservation> expiredReservations = Arrays.asList(reservation1);
        when(reservationRepository.findPendingReservationsCreatedBefore(
                eq(ReservationStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(expiredReservations);

        // Plusieurs lectures
        reader.read();
        reader.read();
        reader.read();

        // Le repository ne devrait être appelé qu'une fois
        verify(reservationRepository, times(1))
                .findPendingReservationsCreatedBefore(any(), any());
    }

    @Test
    @DisplayName("Reset permet une nouvelle initialisation")
    void reset_AllowsNewInitialization() throws Exception {
        List<Reservation> expiredReservations = Arrays.asList(reservation1);
        when(reservationRepository.findPendingReservationsCreatedBefore(
                eq(ReservationStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(expiredReservations);

        // Première exécution
        reader.read();
        reader.read(); // null

        // Reset
        reader.reset();

        // Nouvelle exécution
        Reservation result = reader.read();
        assertNotNull(result);

        // Le repository devrait être appelé deux fois
        verify(reservationRepository, times(2))
                .findPendingReservationsCreatedBefore(any(), any());
    }

    @Test
    @DisplayName("Recherche les réservations créées il y a plus de 24h")
    void read_SearchesReservationsOlderThan24Hours() throws Exception {
        when(reservationRepository.findPendingReservationsCreatedBefore(
                eq(ReservationStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        reader.read();

        // Vérifier que la date de recherche est environ 24h avant maintenant
        verify(reservationRepository).findPendingReservationsCreatedBefore(
                eq(ReservationStatus.PENDING),
                argThat(dateTime -> {
                    LocalDateTime now = LocalDateTime.now();
                    LocalDateTime expected = now.minusHours(24);
                    // Tolérance de 1 minute
                    return dateTime.isAfter(expected.minusMinutes(1)) 
                            && dateTime.isBefore(expected.plusMinutes(1));
                }));
    }
}
