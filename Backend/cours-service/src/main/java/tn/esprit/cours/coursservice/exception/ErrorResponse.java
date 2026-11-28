package tn.esprit.cours.coursservice.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Format JSON unique renvoyé pour toutes les erreurs de l'API.
 * "errors" contient le détail champ -> message pour les erreurs de validation (sinon null).
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> errors
) {
}
