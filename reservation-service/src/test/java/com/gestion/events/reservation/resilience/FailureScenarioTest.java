package com.gestion.events.reservation.resilience;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.client.EventServiceClientWrapper;
import com.gestion.events.reservation.dto.EventInfoDTO;
import com.gestion.events.reservation.exception.EventServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests des scénarios de défaillance pour Resilience4j.
 * Simule des pannes de service et vérifie le comportement des patterns de résilience.
 */
@ExtendWith(MockitoExtension.class)
class FailureScenarioTest {

    @Mock
    private EventServiceClient eventServiceClient;

    private CircuitBreakerRegistry circuitBreakerRegistry;
    private CircuitBreaker circuitBreaker;
    private Long eventId;
    private EventInfoDTO eventInfo;

    @BeforeEach
    void setUp() {
        eventId = 1L;
        eventInfo = EventInfoDTO.builder()
                .id(UUID.randomUUID())
                .title("Concert Test")
                .availableSeats(100)
                .price(new BigDecimal("50.00"))
                .build();

        // Configuration du Circuit Breaker pour les tests
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .slidingWindowSize(5)
                .minimumNumberOfCalls(3)
                .waitDurationInOpenState(Duration.ofSeconds(5))
                .permittedNumberOfCallsInHalfOpenState(2)
                .automaticTransitionFromOpenToHalfOpenEnabled(false)
                .build();

        circuitBreakerRegistry = CircuitBreakerRegistry.of(config);
        circuitBreaker = circuitBreakerRegistry.circuitBreaker("testEventService");
    }

    @Nested
    @DisplayName("Tests Circuit Breaker - Transitions d'état")
    class CircuitBreakerStateTransitionTests {

        @Test
        @DisplayName("Circuit Breaker reste CLOSED après des appels réussis")
        void circuitBreakerStaysClosedAfterSuccessfulCalls() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);

            Supplier<EventInfoDTO> decoratedSupplier = CircuitBreaker.decorateSupplier(
                    circuitBreaker, () -> eventServiceClient.getEventInfo(eventId));

            // 5 appels réussis
            for (int i = 0; i < 5; i++) {
                EventInfoDTO result = decoratedSupplier.get();
                assertNotNull(result);
            }

            assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
            assertEquals(5, circuitBreaker.getMetrics().getNumberOfSuccessfulCalls());
            assertEquals(0, circuitBreaker.getMetrics().getNumberOfFailedCalls());
        }

        @Test
        @DisplayName("Circuit Breaker passe en OPEN après trop d'échecs")
        void circuitBreakerOpensAfterTooManyFailures() {
            when(eventServiceClient.getEventInfo(eventId))
                    .thenThrow(new EventServiceUnavailableException("Service down"));

            Supplier<EventInfoDTO> decoratedSupplier = CircuitBreaker.decorateSupplier(
                    circuitBreaker, () -> eventServiceClient.getEventInfo(eventId));

            // 5 appels échoués (minimum 3 + taux d'échec > 50%)
            for (int i = 0; i < 5; i++) {
                try {
                    decoratedSupplier.get();
                } catch (Exception ignored) {
                }
            }

            assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());
        }

        @Test
        @DisplayName("Circuit Breaker OPEN rejette les appels immédiatement")
        void openCircuitBreakerRejectsCallsImmediately() {
            // Forcer l'ouverture du circuit
            circuitBreaker.transitionToOpenState();

            Supplier<EventInfoDTO> decoratedSupplier = CircuitBreaker.decorateSupplier(
                    circuitBreaker, () -> eventServiceClient.getEventInfo(eventId));

            // L'appel devrait être rejeté sans appeler le service
            assertThrows(io.github.resilience4j.circuitbreaker.CallNotPermittedException.class,
                    decoratedSupplier::get);

            // Le service ne devrait jamais être appelé
            verify(eventServiceClient, never()).getEventInfo(anyLong());
        }

        @Test
        @DisplayName("Circuit Breaker peut passer en HALF_OPEN")
        void circuitBreakerCanTransitionToHalfOpen() {
            circuitBreaker.transitionToOpenState();
            assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());

            circuitBreaker.transitionToHalfOpenState();
            assertEquals(CircuitBreaker.State.HALF_OPEN, circuitBreaker.getState());
        }

        @Test
        @DisplayName("Circuit Breaker se ferme après succès en HALF_OPEN")
        void circuitBreakerClosesAfterSuccessInHalfOpen() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);

            circuitBreaker.transitionToHalfOpenState();

            Supplier<EventInfoDTO> decoratedSupplier = CircuitBreaker.decorateSupplier(
                    circuitBreaker, () -> eventServiceClient.getEventInfo(eventId));

            // 2 appels réussis (permittedNumberOfCallsInHalfOpenState)
            for (int i = 0; i < 2; i++) {
                decoratedSupplier.get();
            }

            assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
        }
    }

    @Nested
    @DisplayName("Tests de métriques Circuit Breaker")
    class CircuitBreakerMetricsTests {

        @Test
        @DisplayName("Les métriques comptent les appels réussis")
        void metricsCountSuccessfulCalls() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);

            Supplier<EventInfoDTO> decoratedSupplier = CircuitBreaker.decorateSupplier(
                    circuitBreaker, () -> eventServiceClient.getEventInfo(eventId));

            decoratedSupplier.get();
            decoratedSupplier.get();
            decoratedSupplier.get();

            assertEquals(3, circuitBreaker.getMetrics().getNumberOfSuccessfulCalls());
        }

        @Test
        @DisplayName("Les métriques comptent les appels échoués")
        void metricsCountFailedCalls() {
            when(eventServiceClient.getEventInfo(eventId))
                    .thenThrow(new EventServiceUnavailableException("Service down"));

            Supplier<EventInfoDTO> decoratedSupplier = CircuitBreaker.decorateSupplier(
                    circuitBreaker, () -> eventServiceClient.getEventInfo(eventId));

            for (int i = 0; i < 3; i++) {
                try {
                    decoratedSupplier.get();
                } catch (Exception ignored) {
                }
            }

            assertEquals(3, circuitBreaker.getMetrics().getNumberOfFailedCalls());
        }

        @Test
        @DisplayName("Les métriques calculent le taux d'échec")
        void metricsCalculateFailureRate() {
            when(eventServiceClient.getEventInfo(eventId))
                    .thenReturn(eventInfo)
                    .thenReturn(eventInfo)
                    .thenThrow(new EventServiceUnavailableException("Service down"))
                    .thenThrow(new EventServiceUnavailableException("Service down"))
                    .thenThrow(new EventServiceUnavailableException("Service down"));

            Supplier<EventInfoDTO> decoratedSupplier = CircuitBreaker.decorateSupplier(
                    circuitBreaker, () -> eventServiceClient.getEventInfo(eventId));

            for (int i = 0; i < 5; i++) {
                try {
                    decoratedSupplier.get();
                } catch (Exception ignored) {
                }
            }

            // 3 échecs sur 5 = 60%
            assertEquals(60.0f, circuitBreaker.getMetrics().getFailureRate(), 0.1f);
        }
    }

    @Nested
    @DisplayName("Tests de récupération après panne")
    class RecoveryTests {

        @Test
        @DisplayName("Le service récupère après une panne temporaire")
        void serviceRecoversAfterTemporaryFailure() {
            // D'abord le service échoue
            when(eventServiceClient.getEventInfo(eventId))
                    .thenThrow(new EventServiceUnavailableException("Service down"))
                    .thenThrow(new EventServiceUnavailableException("Service down"))
                    .thenThrow(new EventServiceUnavailableException("Service down"))
                    .thenReturn(eventInfo); // Puis récupère

            Supplier<EventInfoDTO> decoratedSupplier = CircuitBreaker.decorateSupplier(
                    circuitBreaker, () -> eventServiceClient.getEventInfo(eventId));

            // 3 échecs
            for (int i = 0; i < 3; i++) {
                try {
                    decoratedSupplier.get();
                } catch (Exception ignored) {
                }
            }

            // Le circuit est maintenant OPEN
            assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());

            // Transition manuelle vers HALF_OPEN (en prod, c'est automatique après wait-duration)
            circuitBreaker.transitionToHalfOpenState();

            // L'appel réussit maintenant
            EventInfoDTO result = decoratedSupplier.get();
            assertNotNull(result);
        }

        @Test
        @DisplayName("Reset du Circuit Breaker remet les compteurs à zéro")
        void resetClearsMetrics() {
            when(eventServiceClient.getEventInfo(eventId))
                    .thenThrow(new EventServiceUnavailableException("Service down"));

            Supplier<EventInfoDTO> decoratedSupplier = CircuitBreaker.decorateSupplier(
                    circuitBreaker, () -> eventServiceClient.getEventInfo(eventId));

            // Quelques échecs
            for (int i = 0; i < 3; i++) {
                try {
                    decoratedSupplier.get();
                } catch (Exception ignored) {
                }
            }

            assertTrue(circuitBreaker.getMetrics().getNumberOfFailedCalls() > 0);

            // Reset
            circuitBreaker.reset();

            assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
            assertEquals(0, circuitBreaker.getMetrics().getNumberOfFailedCalls());
            assertEquals(0, circuitBreaker.getMetrics().getNumberOfSuccessfulCalls());
        }
    }

    @Nested
    @DisplayName("Tests de comportement mixte")
    class MixedBehaviorTests {

        @Test
        @DisplayName("Alternance succès/échec maintient le circuit fermé si sous le seuil")
        void alternatingSuccessFailureKeepsCircuitClosedIfBelowThreshold() {
            // Configuration: 50% de seuil d'échec, fenêtre de 5
            // 2 échecs sur 5 = 40% < 50%, donc circuit reste fermé

            when(eventServiceClient.getEventInfo(eventId))
                    .thenReturn(eventInfo)
                    .thenThrow(new EventServiceUnavailableException("Service down"))
                    .thenReturn(eventInfo)
                    .thenThrow(new EventServiceUnavailableException("Service down"))
                    .thenReturn(eventInfo);

            Supplier<EventInfoDTO> decoratedSupplier = CircuitBreaker.decorateSupplier(
                    circuitBreaker, () -> eventServiceClient.getEventInfo(eventId));

            for (int i = 0; i < 5; i++) {
                try {
                    decoratedSupplier.get();
                } catch (Exception ignored) {
                }
            }

            assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
            assertEquals(40.0f, circuitBreaker.getMetrics().getFailureRate(), 0.1f);
        }
    }
}
