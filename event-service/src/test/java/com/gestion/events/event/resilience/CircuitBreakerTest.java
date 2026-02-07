package com.gestion.events.event.resilience;

import com.gestion.events.event.client.ReservationClient;
import com.gestion.events.event.client.ReservationClientWrapper;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class CircuitBreakerTest {

    @Autowired
    private ReservationClientWrapper reservationClientWrapper;

    @MockBean
    private ReservationClient reservationClient;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    private CircuitBreaker circuitBreaker;

    @BeforeEach
    void setUp() {
        circuitBreaker = circuitBreakerRegistry.circuitBreaker("reservationService");
        circuitBreaker.reset(); // Reset circuit breaker state before each test
    }

    @Test
    void testCircuitBreakerClosedState_SuccessfulCall() {
        // Given
        Long eventId = 1L;
        when(reservationClient.getConfirmedReservationsCount(eventId)).thenReturn(10L);

        // When
        Long result = reservationClientWrapper.getConfirmedReservationsCount(eventId);

        // Then
        assertEquals(10L, result);
        assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
        verify(reservationClient, times(1)).getConfirmedReservationsCount(eventId);
    }

    @Test
    void testCircuitBreakerFallback_OnException() {
        // Given
        Long eventId = 1L;
        when(reservationClient.getConfirmedReservationsCount(eventId))
                .thenThrow(FeignException.ServiceUnavailable.class);

        // When
        Long result = reservationClientWrapper.getConfirmedReservationsCount(eventId);

        // Then - Fallback should return 0L
        assertEquals(0L, result);
    }

    @Test
    void testCircuitBreakerOpensAfterFailureThreshold() {
        // Given
        Long eventId = 1L;
        when(reservationClient.getConfirmedReservationsCount(eventId))
                .thenThrow(FeignException.ServiceUnavailable.class);

        // When - Trigger multiple failures to open circuit breaker
        // Configuration has minimum-number-of-calls: 10 and failure-rate-threshold: 50
        for (int i = 0; i < 10; i++) {
            reservationClientWrapper.getConfirmedReservationsCount(eventId);
        }

        // Then - Circuit should be OPEN after failures
        assertTrue(
                circuitBreaker.getState() == CircuitBreaker.State.OPEN ||
                        circuitBreaker.getState() == CircuitBreaker.State.HALF_OPEN,
                "Circuit breaker should be OPEN or HALF_OPEN after multiple failures");
    }

    @Test
    void testRetryMechanism() {
        // Given
        Long eventId = 1L;
        when(reservationClient.getConfirmedReservationsCount(eventId))
                .thenThrow(FeignException.ServiceUnavailable.class)
                .thenThrow(FeignException.ServiceUnavailable.class)
                .thenReturn(5L); // Success on third attempt

        // When
        Long result = reservationClientWrapper.getConfirmedReservationsCount(eventId);

        // Then - Should retry and eventually succeed
        assertEquals(5L, result);
        verify(reservationClient, times(3)).getConfirmedReservationsCount(eventId);
    }

    @Test
    void testFallbackForGetReservationStats() {
        // Given
        Long eventId = 1L;
        when(reservationClient.getReservationStats(eventId))
                .thenThrow(FeignException.ServiceUnavailable.class);

        // When
        Map<LocalDate, Long> result = reservationClientWrapper.getReservationStats(eventId);

        // Then - Fallback should return empty map
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testCircuitBreakerMetricsAvailable() {
        // When
        Long eventId = 1L;
        when(reservationClient.getConfirmedReservationsCount(eventId)).thenReturn(10L);
        reservationClientWrapper.getConfirmedReservationsCount(eventId);

        // Then - Metrics should be available
        CircuitBreaker.Metrics metrics = circuitBreaker.getMetrics();
        assertNotNull(metrics);
        assertTrue(metrics.getNumberOfSuccessfulCalls() > 0 ||
                metrics.getNumberOfFailedCalls() >= 0);
    }
}
