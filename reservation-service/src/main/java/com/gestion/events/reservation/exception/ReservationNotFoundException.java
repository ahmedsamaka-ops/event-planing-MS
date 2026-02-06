package com.gestion.events.reservation.exception;

import java.util.UUID;

/**
 * Exception levée lorsqu'une réservation n'est pas trouvée.
 */
public class ReservationNotFoundException extends RuntimeException {

    public ReservationNotFoundException(String message) {
        super(message);
    }

    public ReservationNotFoundException(UUID id) {
        super("Réservation non trouvée avec l'ID: " + id);
    }
}
