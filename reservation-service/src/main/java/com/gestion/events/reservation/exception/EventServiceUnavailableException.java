package com.gestion.events.reservation.exception;

/**
 * Exception levée lorsque le service d'événements n'est pas disponible.
 */
public class EventServiceUnavailableException extends RuntimeException {

    public EventServiceUnavailableException(String message) {
        super(message);
    }

    public EventServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
