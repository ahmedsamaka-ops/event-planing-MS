package com.gestion.events.event.client;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReservationClientWrapper {

    private final ReservationClient reservationClient;

    @CircuitBreaker(name = "reservationService", fallbackMethod = "getConfirmedReservationsCountFallback")
    @Retry(name = "reservationService")
    @RateLimiter(name = "reservationService")
    @Bulkhead(name = "reservationService")
    public Long getConfirmedReservationsCount(Long eventId) {
        log.debug("Calling reservation service to get count for event {}", eventId);
        return reservationClient.getConfirmedReservationsCount(eventId);
    }

    @CircuitBreaker(name = "reservationService", fallbackMethod = "getReservationStatsFallback")
    @Retry(name = "reservationService")
    @RateLimiter(name = "reservationService")
    @Bulkhead(name = "reservationService")
    public Map<LocalDate, Long> getReservationStats(Long eventId) {
        log.debug("Calling reservation service to get stats for event {}", eventId);
        return reservationClient.getReservationStats(eventId);
    }

    // Fallback methods

    private Long getConfirmedReservationsCountFallback(Long eventId, Exception ex) {
        log.error("Fallback triggered for getConfirmedReservationsCount for event {}. Error: {}", eventId,
                ex.getMessage());
        return 0L; // Return 0 as default when service is unavailable
    }

    private Map<LocalDate, Long> getReservationStatsFallback(Long eventId, Exception ex) {
        log.error("Fallback triggered for getReservationStats for event {}. Error: {}", eventId, ex.getMessage());
        return Collections.emptyMap(); // Return empty map as default
    }
}
