package com.gestion.events.reservation.exception;

/**
 * Exception levée lorsqu'une opération non autorisée est tentée sur une réservation.
 */
public class ReservationNotModifiableException extends RuntimeException {

    public ReservationNotModifiableException(String message) {
        super(message);
    }
}
