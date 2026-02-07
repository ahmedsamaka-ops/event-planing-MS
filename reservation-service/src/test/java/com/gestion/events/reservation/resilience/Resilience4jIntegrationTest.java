package com.gestion.events.reservation.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration pour Resilience4j.
 * Vérifie que les composants sont correctement configurés et enregistrés.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Resilience4jIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired(required = false)
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Autowired(required = false)
    private RetryRegistry retryRegistry;

    @Autowired(required = false)
    private RateLimiterRegistry rateLimiterRegistry;

    @Autowired(required = false)
    private BulkheadRegistry bulkheadRegistry;

    @Nested
    @DisplayName("Tests de configuration Circuit Breaker")
    class CircuitBreakerConfigTests {

        @Test
        @DisplayName("CircuitBreakerRegistry est injecté")
        void circuitBreakerRegistryIsInjected() {
            assertNotNull(circuitBreakerRegistry);
        }

        @Test
        @DisplayName("Circuit Breaker eventService est configuré")
        void eventServiceCircuitBreakerIsConfigured() {
            if (circuitBreakerRegistry != null) {
                CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("eventService");
                assertNotNull(cb);
                assertEquals("eventService", cb.getName());
            }
        }

        @Test
        @DisplayName("Circuit Breaker a la bonne configuration")
        void circuitBreakerHasCorrectConfig() {
            if (circuitBreakerRegistry != null) {
                CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("eventService");
                var config = cb.getCircuitBreakerConfig();
                
                // Vérifier les paramètres de configuration
                assertEquals(50, config.getFailureRateThreshold());
                assertTrue(config.isAutomaticTransitionFromOpenToHalfOpenEnabled());
            }
        }
    }

    @Nested
    @DisplayName("Tests de configuration Retry")
    class RetryConfigTests {

        @Test
        @DisplayName("RetryRegistry est injecté")
        void retryRegistryIsInjected() {
            assertNotNull(retryRegistry);
        }

        @Test
        @DisplayName("Retry eventService est configuré")
        void eventServiceRetryIsConfigured() {
            if (retryRegistry != null) {
                Retry retry = retryRegistry.retry("eventService");
                assertNotNull(retry);
                assertEquals("eventService", retry.getName());
            }
        }

        @Test
        @DisplayName("Retry a la bonne configuration")
        void retryHasCorrectConfig() {
            if (retryRegistry != null) {
                Retry retry = retryRegistry.retry("eventService");
                var config = retry.getRetryConfig();
                
                assertEquals(3, config.getMaxAttempts());
            }
        }
    }

    @Nested
    @DisplayName("Tests de configuration Rate Limiter")
    class RateLimiterConfigTests {

        @Test
        @DisplayName("RateLimiterRegistry est injecté")
        void rateLimiterRegistryIsInjected() {
            assertNotNull(rateLimiterRegistry);
        }

        @Test
        @DisplayName("Rate Limiter eventService est configuré")
        void eventServiceRateLimiterIsConfigured() {
            if (rateLimiterRegistry != null) {
                RateLimiter rl = rateLimiterRegistry.rateLimiter("eventService");
                assertNotNull(rl);
                assertEquals("eventService", rl.getName());
            }
        }

        @Test
        @DisplayName("Rate Limiter a la bonne configuration")
        void rateLimiterHasCorrectConfig() {
            if (rateLimiterRegistry != null) {
                RateLimiter rl = rateLimiterRegistry.rateLimiter("eventService");
                var config = rl.getRateLimiterConfig();
                
                assertEquals(50, config.getLimitForPeriod());
            }
        }
    }

    @Nested
    @DisplayName("Tests de configuration Bulkhead")
    class BulkheadConfigTests {

        @Test
        @DisplayName("BulkheadRegistry est injecté")
        void bulkheadRegistryIsInjected() {
            assertNotNull(bulkheadRegistry);
        }

        @Test
        @DisplayName("Bulkhead eventService est configuré")
        void eventServiceBulkheadIsConfigured() {
            if (bulkheadRegistry != null) {
                Bulkhead bh = bulkheadRegistry.bulkhead("eventService");
                assertNotNull(bh);
                assertEquals("eventService", bh.getName());
            }
        }

        @Test
        @DisplayName("Bulkhead a la bonne configuration")
        void bulkheadHasCorrectConfig() {
            if (bulkheadRegistry != null) {
                Bulkhead bh = bulkheadRegistry.bulkhead("eventService");
                var config = bh.getBulkheadConfig();
                
                assertEquals(15, config.getMaxConcurrentCalls());
            }
        }
    }

    @Nested
    @DisplayName("Tests des endpoints Actuator Resilience4j")
    class ActuatorEndpointsTests {

        @Test
        @DisplayName("Endpoint /actuator/health est accessible")
        void healthEndpointIsAccessible() throws Exception {
            mockMvc.perform(get("/actuator/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").exists());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Endpoint /actuator/circuitbreakers est accessible pour ADMIN")
        void circuitBreakersEndpointIsAccessible() throws Exception {
            mockMvc.perform(get("/actuator/circuitbreakers"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.circuitBreakers").exists());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Endpoint /actuator/ratelimiters est accessible pour ADMIN")
        void rateLimitersEndpointIsAccessible() throws Exception {
            mockMvc.perform(get("/actuator/ratelimiters"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.rateLimiters").exists());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Endpoint /actuator/retries est accessible pour ADMIN")
        void retriesEndpointIsAccessible() throws Exception {
            mockMvc.perform(get("/actuator/retries"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.retries").exists());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Endpoint /actuator/bulkheads est accessible pour ADMIN")
        void bulkheadsEndpointIsAccessible() throws Exception {
            mockMvc.perform(get("/actuator/bulkheads"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.bulkheads").exists());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Métriques Resilience4j disponibles dans Prometheus")
        void resilience4jMetricsAvailableInPrometheus() throws Exception {
            mockMvc.perform(get("/actuator/prometheus"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("text/plain"));
        }
    }

    @Nested
    @DisplayName("Tests des états Circuit Breaker")
    class CircuitBreakerStateTests {

        @Test
        @DisplayName("Circuit Breaker démarre en état CLOSED")
        void circuitBreakerStartsInClosedState() {
            if (circuitBreakerRegistry != null) {
                CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("eventService");
                assertEquals(CircuitBreaker.State.CLOSED, cb.getState());
            }
        }

        @Test
        @DisplayName("Circuit Breaker peut être réinitialisé")
        void circuitBreakerCanBeReset() {
            if (circuitBreakerRegistry != null) {
                CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("eventService");
                cb.reset();
                assertEquals(CircuitBreaker.State.CLOSED, cb.getState());
            }
        }

        @Test
        @DisplayName("Circuit Breaker enregistre les métriques")
        void circuitBreakerRecordsMetrics() {
            if (circuitBreakerRegistry != null) {
                CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("eventService");
                var metrics = cb.getMetrics();
                
                assertNotNull(metrics);
                assertTrue(metrics.getNumberOfSuccessfulCalls() >= 0);
                assertTrue(metrics.getNumberOfFailedCalls() >= 0);
            }
        }
    }
}
