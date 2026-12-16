package com.awd.reclamation.exception;

/**
 * Valeur déjà utilisée (référence...) ou conflit d'état → 409 Conflict.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
