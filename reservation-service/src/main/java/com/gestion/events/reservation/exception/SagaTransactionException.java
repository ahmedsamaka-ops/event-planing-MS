package com.gestion.events.reservation.exception;

/**
 * Exception levée lors d'une erreur dans une transaction Saga.
 */
public class SagaTransactionException extends RuntimeException {

    private final String sagaId;
    private final String step;

    public SagaTransactionException(String message, String sagaId, String step) {
        super(message);
        this.sagaId = sagaId;
        this.step = step;
    }

    public SagaTransactionException(String message, String sagaId, String step, Throwable cause) {
        super(message, cause);
        this.sagaId = sagaId;
        this.step = step;
    }

    public String getSagaId() {
        return sagaId;
    }

    public String getStep() {
        return step;
    }
}
