package com.gestion.events.reservation.actuator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests des endpoints Actuator pour le Reservation Service.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ActuatorEndpointsTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    @DisplayName("Tests des endpoints publics")
    class PublicEndpointsTests {

        @Test
        @DisplayName("GET /actuator/health est accessible sans authentification")
        void healthEndpointIsPublic() throws Exception {
            mockMvc.perform(get("/actuator/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").exists());
        }

        @Test
        @DisplayName("GET /actuator/health/liveness est accessible")
        void livenessEndpointIsPublic() throws Exception {
            mockMvc.perform(get("/actuator/health/liveness"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("GET /actuator/health/readiness est accessible")
        void readinessEndpointIsPublic() throws Exception {
            mockMvc.perform(get("/actuator/health/readiness"))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Tests des endpoints protégés")
    class ProtectedEndpointsTests {

        @Test
        @DisplayName("GET /actuator/metrics nécessite ADMIN")
        void metricsEndpointRequiresAdmin() throws Exception {
            mockMvc.perform(get("/actuator/metrics"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /actuator/metrics accessible avec ADMIN")
        void metricsEndpointAccessibleWithAdmin() throws Exception {
            mockMvc.perform(get("/actuator/metrics"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.names").isArray());
        }

        @Test
        @DisplayName("GET /actuator/info nécessite ADMIN")
        void infoEndpointRequiresAdmin() throws Exception {
            mockMvc.perform(get("/actuator/info"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /actuator/info accessible avec ADMIN")
        void infoEndpointAccessibleWithAdmin() throws Exception {
            mockMvc.perform(get("/actuator/info"))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("GET /actuator/metrics interdit pour CLIENT")
        void metricsEndpointForbiddenForClient() throws Exception {
            mockMvc.perform(get("/actuator/metrics"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("Tests des métriques custom")
    class CustomMetricsTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Métrique reservations.created existe")
        void reservationsCreatedMetricExists() throws Exception {
            mockMvc.perform(get("/actuator/metrics/reservations.created"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("reservations.created"))
                    .andExpect(jsonPath("$.measurements").isArray());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Métrique reservations.cancelled existe")
        void reservationsCancelledMetricExists() throws Exception {
            mockMvc.perform(get("/actuator/metrics/reservations.cancelled"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("reservations.cancelled"));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Métrique reservations.confirmed existe")
        void reservationsConfirmedMetricExists() throws Exception {
            mockMvc.perform(get("/actuator/metrics/reservations.confirmed"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("reservations.confirmed"));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Métrique reservations.active existe")
        void reservationsActiveMetricExists() throws Exception {
            mockMvc.perform(get("/actuator/metrics/reservations.active"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("reservations.active"));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Métrique reservation.processing.duration existe")
        void reservationProcessingDurationMetricExists() throws Exception {
            mockMvc.perform(get("/actuator/metrics/reservation.processing.duration"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("reservation.processing.duration"));
        }
    }

    @Nested
    @DisplayName("Tests des health checks personnalisés")
    class CustomHealthChecksTests {

        @Test
        @DisplayName("Health check inclut le statut de la base de données")
        void healthIncludesDatabaseStatus() throws Exception {
            mockMvc.perform(get("/actuator/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Health details visibles pour ADMIN")
        void healthDetailsVisibleForAdmin() throws Exception {
            mockMvc.perform(get("/actuator/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.components").exists());
        }
    }

    @Nested
    @DisplayName("Tests Prometheus")
    class PrometheusTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Endpoint Prometheus accessible")
        void prometheusEndpointAccessible() throws Exception {
            mockMvc.perform(get("/actuator/prometheus"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("text/plain"));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Prometheus contient les métriques custom")
        void prometheusContainsCustomMetrics() throws Exception {
            mockMvc.perform(get("/actuator/prometheus"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(org.hamcrest.Matchers.containsString("reservations_created")));
        }
    }
}
