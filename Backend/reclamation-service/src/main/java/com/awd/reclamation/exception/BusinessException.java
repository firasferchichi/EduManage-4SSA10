package com.awd.reclamation.exception;

/**
 * Règle métier non respectée (ex : date de fin avant la date de début) → 400 Bad Request.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
