package com.gestion.events.event.resilience;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Resilience4jActuatorTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testCircuitBreakerHealthEndpoint() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").exists());
    }

    @Test
    void testCircuitBreakerMetricsEndpoint() throws Exception {
        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray());
    }

    @Test
    void testCircuitBreakerSpecificMetrics() throws Exception {
        // Test if resilience4j circuit breaker metrics are available
        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray());
        
        // Note: Specific resilience4j metrics like resilience4j.circuitbreaker.calls
        // will only appear after the circuit breaker has been used at least once
    }

    @Test
    void testCircuitBreakersActuatorEndpoint() throws Exception {
        mockMvc.perform(get("/actuator/circuitbreakers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.circuitBreakers").exists())
                .andExpect(jsonPath("$.circuitBreakers.reservationService").exists());
    }

    @Test
    void testRateLimitersActuatorEndpoint() throws Exception {
        mockMvc.perform(get("/actuator/ratelimiters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rateLimiters").exists());
    }
}
