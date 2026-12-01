package com.awd.reclamation.exception;

/**
 * Ressource introuvable → 404 Not Found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String ressource, Object id) {
        super(ressource + " introuvable (id = " + id + ")");
    }
}
