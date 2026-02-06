package com.gestion.events.reservation.saga;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Contexte d'une transaction Saga.
 * Contient toutes les informations nécessaires pour orchestrer et compenser.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SagaContext {

    private String sagaId;
    private SagaStatus status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    
    // Données de la réservation
    private UUID reservationId;
    private UUID userId;
    private UUID eventId;
    private Integer nombrePlaces;
    
    // État des étapes
    private boolean availabilityChecked;
    private boolean seatsReserved;
    private boolean reservationCreated;
    private boolean notificationSent;
    
    // Historique des étapes
    @Builder.Default
    private List<SagaStep> steps = new ArrayList<>();
    
    // Erreurs éventuelles
    private String errorMessage;
    private String failedStep;
    
    /**
     * Crée un nouveau contexte Saga.
     */
    public static SagaContext create(UUID userId, UUID eventId, Integer nombrePlaces) {
        return SagaContext.builder()
                .sagaId(UUID.randomUUID().toString())
                .status(SagaStatus.STARTED)
                .startedAt(LocalDateTime.now())
                .userId(userId)
                .eventId(eventId)
                .nombrePlaces(nombrePlaces)
                .steps(new ArrayList<>())
                .build();
    }
    
    /**
     * Ajoute une étape au contexte.
     */
    public void addStep(String stepName, boolean success, String message) {
        SagaStep step = SagaStep.builder()
                .stepName(stepName)
                .success(success)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
        this.steps.add(step);
    }
    
    /**
     * Marque la saga comme échouée.
     */
    public void fail(String step, String errorMessage) {
        this.status = SagaStatus.FAILED;
        this.failedStep = step;
        this.errorMessage = errorMessage;
        addStep(step, false, errorMessage);
    }
    
    /**
     * Marque la saga comme complétée.
     */
    public void complete() {
        this.status = SagaStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }
    
    /**
     * Vérifie si un timeout est dépassé (30 secondes par défaut).
     */
    public boolean isTimedOut() {
        return startedAt.plusSeconds(30).isBefore(LocalDateTime.now());
    }
    
    /**
     * Représente une étape de la Saga.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SagaStep {
        private String stepName;
        private boolean success;
        private String message;
        private LocalDateTime timestamp;
    }
}
