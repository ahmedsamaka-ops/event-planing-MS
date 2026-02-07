package com.gestion.events.reservation.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ReservationMetrics {

    private final Counter reservationsCreatedCounter;
    private final Counter reservationsCancelledCounter;
    private final Counter reservationsConfirmedCounter;
    private final Timer reservationProcessingTimer;
    private final AtomicInteger activeReservations;

    public ReservationMetrics(MeterRegistry registry) {
        this.reservationsCreatedCounter = Counter.builder("reservations.created")
                .description("Total number of reservations created")
                .tag("type", "business")
                .register(registry);

        this.reservationsCancelledCounter = Counter.builder("reservations.cancelled")
                .description("Total number of reservations cancelled")
                .tag("type", "business")
                .register(registry);

        this.reservationsConfirmedCounter = Counter.builder("reservations.confirmed")
                .description("Total number of reservations confirmed")
                .tag("type", "business")
                .register(registry);

        this.reservationProcessingTimer = Timer.builder("reservation.processing.duration")
                .description("Time taken to process reservations")
                .tag("type", "business")
                .register(registry);

        this.activeReservations = new AtomicInteger(0);
        Gauge.builder("reservations.active", activeReservations, AtomicInteger::get)
                .description("Number of active reservations")
                .tag("type", "business")
                .register(registry);
    }

    public void incrementReservationsCreated() {
        reservationsCreatedCounter.increment();
        activeReservations.incrementAndGet();
    }

    public void incrementReservationsCancelled() {
        reservationsCancelledCounter.increment();
        activeReservations.decrementAndGet();
    }

    public void incrementReservationsConfirmed() {
        reservationsConfirmedCounter.increment();
    }

    public Timer getReservationProcessingTimer() {
        return reservationProcessingTimer;
    }

    public void setActiveReservations(int count) {
        activeReservations.set(count);
    }
}
