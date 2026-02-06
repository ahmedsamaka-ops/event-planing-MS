package com.gestion.events.reservation.exception;

/**
 * Exception levée lorsqu'il n'y a pas assez de places disponibles.
 */
public class InsufficientSeatsException extends RuntimeException {

    public InsufficientSeatsException(String message) {
        super(message);
    }

    public InsufficientSeatsException(int requested, int available) {
        super(String.format("Nombre de places insuffisant. Demandé: %d, Disponible: %d", requested, available));
    }
}
