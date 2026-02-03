package com.gestion.events.client.exception;

import java.util.UUID;

/**
 * Exception levée lorsqu'un client n'est pas trouvé
 */
public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(String message) {
        super(message);
    }

    public ClientNotFoundException(UUID id) {
        super("Client non trouvé avec l'ID: " + id);
    }

    public ClientNotFoundException(String field, String value) {
        super("Client non trouvé avec " + field + ": " + value);
    }
}
