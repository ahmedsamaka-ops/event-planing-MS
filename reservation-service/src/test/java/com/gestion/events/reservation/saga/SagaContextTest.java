package com.gestion.events.reservation.saga;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour le SagaContext.
 */
class SagaContextTest {

    @Test
    @DisplayName("Création d'un contexte Saga")
    void testCreateSagaContext() {
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        Integer nombrePlaces = 5;

        SagaContext context = SagaContext.create(userId, eventId, nombrePlaces);

        assertNotNull(context);
        assertNotNull(context.getSagaId());
        assertEquals(SagaStatus.STARTED, context.getStatus());
        assertEquals(userId, context.getUserId());
        assertEquals(eventId, context.getEventId());
        assertEquals(nombrePlaces, context.getNombrePlaces());
        assertNotNull(context.getStartedAt());
        assertNotNull(context.getSteps());
        assertTrue(context.getSteps().isEmpty());
    }

    @Test
    @DisplayName("Ajouter une étape au contexte")
    void testAddStep() {
        SagaContext context = SagaContext.create(UUID.randomUUID(), UUID.randomUUID(), 2);

        context.addStep("CHECK_AVAILABILITY", true, "5 places disponibles");

        assertEquals(1, context.getSteps().size());
        assertEquals("CHECK_AVAILABILITY", context.getSteps().get(0).getStepName());
        assertTrue(context.getSteps().get(0).isSuccess());
        assertEquals("5 places disponibles", context.getSteps().get(0).getMessage());
    }

    @Test
    @DisplayName("Marquer la saga comme échouée")
    void testFailSaga() {
        SagaContext context = SagaContext.create(UUID.randomUUID(), UUID.randomUUID(), 2);

        context.fail("RESERVE_SEATS", "Places insuffisantes");

        assertEquals(SagaStatus.FAILED, context.getStatus());
        assertEquals("RESERVE_SEATS", context.getFailedStep());
        assertEquals("Places insuffisantes", context.getErrorMessage());
        assertEquals(1, context.getSteps().size());
        assertFalse(context.getSteps().get(0).isSuccess());
    }

    @Test
    @DisplayName("Compléter la saga avec succès")
    void testCompleteSaga() {
        SagaContext context = SagaContext.create(UUID.randomUUID(), UUID.randomUUID(), 2);

        context.complete();

        assertEquals(SagaStatus.COMPLETED, context.getStatus());
        assertNotNull(context.getCompletedAt());
    }

    @Test
    @DisplayName("Vérifier le timeout d'une saga")
    void testSagaTimeout() {
        SagaContext context = SagaContext.builder()
                .sagaId(UUID.randomUUID().toString())
                .startedAt(LocalDateTime.now().minusSeconds(35))
                .status(SagaStatus.STARTED)
                .build();

        assertTrue(context.isTimedOut(), "Une saga de plus de 30 secondes devrait être en timeout");
    }

    @Test
    @DisplayName("Une saga récente n'est pas en timeout")
    void testSagaNotTimedOut() {
        SagaContext context = SagaContext.create(UUID.randomUUID(), UUID.randomUUID(), 2);

        assertFalse(context.isTimedOut(), "Une saga récente ne devrait pas être en timeout");
    }

    @Test
    @DisplayName("Progression des étapes de la saga")
    void testSagaStepsProgression() {
        SagaContext context = SagaContext.create(UUID.randomUUID(), UUID.randomUUID(), 3);

        // Étape 1
        context.addStep("CHECK_AVAILABILITY", true, "OK");
        context.setAvailabilityChecked(true);

        // Étape 2
        context.addStep("RESERVE_SEATS", true, "3 places réservées");
        context.setSeatsReserved(true);

        // Étape 3
        context.addStep("CREATE_RESERVATION", true, "Réservation créée");
        context.setReservationCreated(true);
        context.setReservationId(UUID.randomUUID());

        // Étape 4
        context.addStep("PUBLISH_EVENT", true, "Événement publié");
        context.setNotificationSent(true);

        context.complete();

        assertEquals(4, context.getSteps().size());
        assertTrue(context.isAvailabilityChecked());
        assertTrue(context.isSeatsReserved());
        assertTrue(context.isReservationCreated());
        assertTrue(context.isNotificationSent());
        assertEquals(SagaStatus.COMPLETED, context.getStatus());
    }
}
