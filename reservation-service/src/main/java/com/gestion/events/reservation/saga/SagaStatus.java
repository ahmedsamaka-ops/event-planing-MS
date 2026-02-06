package com.gestion.events.reservation.saga;

/**
 * Enum représentant les états d'une transaction Saga.
 */
public enum SagaStatus {
    
    /**
     * Transaction démarrée
     */
    STARTED,
    
    /**
     * Vérification de disponibilité en cours
     */
    CHECKING_AVAILABILITY,
    
    /**
     * Places réservées dans le service événement
     */
    SEATS_RESERVED,
    
    /**
     * Réservation créée localement
     */
    RESERVATION_CREATED,
    
    /**
     * Transaction complétée avec succès
     */
    COMPLETED,
    
    /**
     * Compensation en cours (rollback)
     */
    COMPENSATING,
    
    /**
     * Transaction annulée (après compensation)
     */
    CANCELLED,
    
    /**
     * Transaction échouée
     */
    FAILED,
    
    /**
     * Timeout de la transaction
     */
    TIMEOUT
}
