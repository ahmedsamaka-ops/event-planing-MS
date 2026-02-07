package com.gestion.events.reservation.health;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import org.springframework.kafka.core.KafkaTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour les Health Indicators personnalisés.
 */
@ExtendWith(MockitoExtension.class)
class HealthIndicatorTest {

    @Nested
    @DisplayName("Tests DatabaseHealthIndicator")
    class DatabaseHealthIndicatorTests {

        @Mock
        private DataSource dataSource;

        @Mock
        private Connection connection;

        @InjectMocks
        private DatabaseHealthIndicator healthIndicator;

        @Test
        @DisplayName("Retourne UP quand la connexion est valide")
        void returnsUpWhenConnectionIsValid() throws SQLException {
            when(dataSource.getConnection()).thenReturn(connection);
            when(connection.isValid(2)).thenReturn(true);

            Health health = healthIndicator.health();

            assertEquals(Status.UP, health.getStatus());
            assertEquals("PostgreSQL", health.getDetails().get("database"));
            assertEquals("Connection successful", health.getDetails().get("status"));
        }

        @Test
        @DisplayName("Retourne DOWN quand la connexion n'est pas valide")
        void returnsDownWhenConnectionIsInvalid() throws SQLException {
            when(dataSource.getConnection()).thenReturn(connection);
            when(connection.isValid(2)).thenReturn(false);

            Health health = healthIndicator.health();

            assertEquals(Status.DOWN, health.getStatus());
            assertEquals("Connection validation failed", health.getDetails().get("error"));
        }

        @Test
        @DisplayName("Retourne DOWN quand une SQLException est levée")
        void returnsDownOnSQLException() throws SQLException {
            when(dataSource.getConnection()).thenThrow(new SQLException("Connection refused"));

            Health health = healthIndicator.health();

            assertEquals(Status.DOWN, health.getStatus());
            assertTrue(health.getDetails().get("error").toString().contains("Connection refused"));
        }
    }

    @Nested
    @DisplayName("Tests KafkaHealthIndicator")
    class KafkaHealthIndicatorTests {

        @Mock
        private KafkaTemplate<String, Object> kafkaTemplate;

        @InjectMocks
        private KafkaHealthIndicator healthIndicator;

        @Test
        @DisplayName("Retourne UP quand Kafka est connecté")
        void returnsUpWhenKafkaIsConnected() {
            // Simuler des métriques Kafka avec un client-id
            Map<org.apache.kafka.common.MetricName, Object> metrics = new HashMap<>();
            org.apache.kafka.common.MetricName metricName = new org.apache.kafka.common.MetricName(
                    "test-metric", "producer-metrics", "Test metric",
                    Map.of("client-id", "producer-1"));
            metrics.put(metricName, new Object());
            
            when(kafkaTemplate.metrics()).thenReturn(metrics);

            Health health = healthIndicator.health();

            assertEquals(Status.UP, health.getStatus());
            assertEquals("Connected", health.getDetails().get("status"));
        }

        @Test
        @DisplayName("Retourne UNKNOWN quand pas de métriques disponibles")
        void returnsUnknownWhenNoMetricsAvailable() {
            when(kafkaTemplate.metrics()).thenReturn(Collections.emptyMap());

            Health health = healthIndicator.health();

            assertEquals(Status.UNKNOWN, health.getStatus());
            assertEquals("No metrics available", health.getDetails().get("status"));
        }

        @Test
        @DisplayName("Retourne DOWN quand une exception est levée")
        void returnsDownOnException() {
            when(kafkaTemplate.metrics()).thenThrow(new RuntimeException("Kafka broker unavailable"));

            Health health = healthIndicator.health();

            assertEquals(Status.DOWN, health.getStatus());
            assertTrue(health.getDetails().get("error").toString().contains("Kafka broker unavailable"));
        }
    }
}
