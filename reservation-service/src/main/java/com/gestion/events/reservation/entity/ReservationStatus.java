package com.gestion.events.reservation.entity;

/**
 * Enum représentant les différents statuts possibles d'une réservation.
 */
public enum ReservationStatus {
    
    /**
     * Réservation en attente de confirmation
     */
    PENDING,
    
    /**
     * Réservation confirmée
     */
    CONFIRMED,
    
    /**
     * Réservation annulée par l'utilisateur ou le système
     */
    CANCELLED,
    
    /**
     * Réservation expirée (non confirmée dans les délais)
     */
    EXPIRED
}
