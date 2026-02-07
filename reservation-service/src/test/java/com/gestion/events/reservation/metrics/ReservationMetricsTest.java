package com.gestion.events.reservation.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour les métriques de réservation.
 */
class ReservationMetricsTest {

    private MeterRegistry meterRegistry;
    private ReservationMetrics reservationMetrics;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        reservationMetrics = new ReservationMetrics(meterRegistry);
    }

    @Test
    @DisplayName("Counter reservations.created est enregistré")
    void reservationsCreatedCounterIsRegistered() {
        assertNotNull(meterRegistry.find("reservations.created").counter());
    }

    @Test
    @DisplayName("Counter reservations.cancelled est enregistré")
    void reservationsCancelledCounterIsRegistered() {
        assertNotNull(meterRegistry.find("reservations.cancelled").counter());
    }

    @Test
    @DisplayName("Counter reservations.confirmed est enregistré")
    void reservationsConfirmedCounterIsRegistered() {
        assertNotNull(meterRegistry.find("reservations.confirmed").counter());
    }

    @Test
    @DisplayName("Timer reservation.processing.duration est enregistré")
    void reservationProcessingTimerIsRegistered() {
        assertNotNull(meterRegistry.find("reservation.processing.duration").timer());
    }

    @Test
    @DisplayName("Gauge reservations.active est enregistré")
    void reservationsActiveGaugeIsRegistered() {
        assertNotNull(meterRegistry.find("reservations.active").gauge());
    }

    @Test
    @DisplayName("incrementReservationsCreated incrémente le compteur et le gauge")
    void incrementReservationsCreatedIncrementsCounterAndGauge() {
        double initialCount = meterRegistry.find("reservations.created").counter().count();
        double initialActive = meterRegistry.find("reservations.active").gauge().value();

        reservationMetrics.incrementReservationsCreated();

        assertEquals(initialCount + 1, meterRegistry.find("reservations.created").counter().count());
        assertEquals(initialActive + 1, meterRegistry.find("reservations.active").gauge().value());
    }

    @Test
    @DisplayName("incrementReservationsCancelled incrémente le compteur et décrémente le gauge")
    void incrementReservationsCancelledIncrementsCounterAndDecrementsGauge() {
        // D'abord créer une réservation
        reservationMetrics.incrementReservationsCreated();
        
        double initialCount = meterRegistry.find("reservations.cancelled").counter().count();
        double initialActive = meterRegistry.find("reservations.active").gauge().value();

        reservationMetrics.incrementReservationsCancelled();

        assertEquals(initialCount + 1, meterRegistry.find("reservations.cancelled").counter().count());
        assertEquals(initialActive - 1, meterRegistry.find("reservations.active").gauge().value());
    }

    @Test
    @DisplayName("incrementReservationsConfirmed incrémente uniquement le compteur")
    void incrementReservationsConfirmedIncrementsOnlyCounter() {
        reservationMetrics.incrementReservationsCreated();
        double initialCount = meterRegistry.find("reservations.confirmed").counter().count();
        double initialActive = meterRegistry.find("reservations.active").gauge().value();

        reservationMetrics.incrementReservationsConfirmed();

        assertEquals(initialCount + 1, meterRegistry.find("reservations.confirmed").counter().count());
        assertEquals(initialActive, meterRegistry.find("reservations.active").gauge().value());
    }

    @Test
    @DisplayName("setActiveReservations définit la valeur du gauge")
    void setActiveReservationsSetsGaugeValue() {
        reservationMetrics.setActiveReservations(42);

        assertEquals(42, meterRegistry.find("reservations.active").gauge().value());
    }

    @Test
    @DisplayName("getReservationProcessingTimer retourne le timer")
    void getReservationProcessingTimerReturnsTimer() {
        assertNotNull(reservationMetrics.getReservationProcessingTimer());
        assertEquals("reservation.processing.duration", 
                reservationMetrics.getReservationProcessingTimer().getId().getName());
    }

    @Test
    @DisplayName("Les métriques ont le tag type=business")
    void metricsHaveBusinessTag() {
        var counter = meterRegistry.find("reservations.created").counter();
        assertNotNull(counter);
        assertEquals("business", counter.getId().getTag("type"));
    }

    @Test
    @DisplayName("Plusieurs incréments fonctionnent correctement")
    void multipleIncrementsWorkCorrectly() {
        for (int i = 0; i < 10; i++) {
            reservationMetrics.incrementReservationsCreated();
        }
        for (int i = 0; i < 3; i++) {
            reservationMetrics.incrementReservationsCancelled();
        }
        for (int i = 0; i < 5; i++) {
            reservationMetrics.incrementReservationsConfirmed();
        }

        assertEquals(10, meterRegistry.find("reservations.created").counter().count());
        assertEquals(3, meterRegistry.find("reservations.cancelled").counter().count());
        assertEquals(5, meterRegistry.find("reservations.confirmed").counter().count());
        assertEquals(7, meterRegistry.find("reservations.active").gauge().value()); // 10 - 3
    }
}
