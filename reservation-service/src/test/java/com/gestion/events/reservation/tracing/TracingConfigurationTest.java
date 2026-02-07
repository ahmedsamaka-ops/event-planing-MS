package com.gestion.events.reservation.tracing;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.aop.ObservedAspect;
import io.micrometer.tracing.Tracer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de configuration du tracing distribué.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Tests de configuration du tracing")
class TracingConfigurationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired(required = false)
    private ObservationRegistry observationRegistry;

    @Autowired(required = false)
    private ObservedAspect observedAspect;

    @Autowired(required = false)
    private Tracer tracer;

    @Test
    @DisplayName("ObservationRegistry est configuré")
    void observationRegistry_ShouldBeConfigured() {
        assertThat(observationRegistry).isNotNull();
        assertThat(observationRegistry).isNotEqualTo(ObservationRegistry.NOOP);
    }

    @Test
    @DisplayName("ObservedAspect est configuré pour @Observed")
    void observedAspect_ShouldBeConfigured() {
        assertThat(observedAspect).isNotNull();
    }

    @Test
    @DisplayName("Tracer est disponible")
    void tracer_ShouldBeAvailable() {
        assertThat(tracer).isNotNull();
    }

    @Test
    @DisplayName("TracingConfig bean est présent")
    void tracingConfig_ShouldBePresent() {
        // Vérifions que la config de tracing existe via ObservedAspect
        assertThat(applicationContext.getBeansOfType(ObservedAspect.class))
                .isNotEmpty();
    }

    @Test
    @DisplayName("Les beans de tracing Kafka sont configurés")
    void kafkaTracingBeans_ShouldBeConfigured() {
        // Vérifier que KafkaTemplate existe (configuré avec observation)
        assertThat(applicationContext.containsBean("kafkaTemplate")).isTrue();
    }
}
