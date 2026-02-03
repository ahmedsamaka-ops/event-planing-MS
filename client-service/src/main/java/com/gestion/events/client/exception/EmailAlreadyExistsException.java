package com.gestion.events.client.exception;

/**
 * Exception levée lorsqu'un email est déjà utilisé
 */
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("Un client avec l'email '" + email + "' existe déjà");
    }
}
