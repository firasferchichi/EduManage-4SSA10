package tn.esprit.cours.coursservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Corps de la requête POST /api/cours/{id}/inscriptions.
 * Exemple JSON : { "etudiantId": 12 }
 */
public record InscriptionRequest(
        @NotNull(message = "L'id de l'étudiant est obligatoire")
        @Positive(message = "L'id de l'étudiant doit être strictement positif")
        Long etudiantId
) {
}
