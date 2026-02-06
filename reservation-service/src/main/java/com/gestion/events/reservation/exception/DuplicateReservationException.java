package com.gestion.events.reservation.exception;

/**
 * Exception levée lorsqu'une réservation avec la même clé d'idempotence existe déjà.
 */
public class DuplicateReservationException extends RuntimeException {

    public DuplicateReservationException(String message) {
        super(message);
    }

    public DuplicateReservationException(String idempotencyKey, String existingId) {
        super(String.format("Une réservation existe déjà avec cette clé d'idempotence: %s (ID: %s)", 
                idempotencyKey, existingId));
    }
}
