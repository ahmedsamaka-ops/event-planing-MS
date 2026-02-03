package com.gestion.events.client.exception;

/**
 * Exception levée lorsque le service de réservation est indisponible
 */
public class ReservationServiceUnavailableException extends RuntimeException {

    public ReservationServiceUnavailableException(String message) {
        super(message);
    }

    public ReservationServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
