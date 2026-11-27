package com.awd.enseignant.exception;

/**
 * Valeur déjà utilisée (matricule, email, code...) ou conflit d'état → 409 Conflict.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
