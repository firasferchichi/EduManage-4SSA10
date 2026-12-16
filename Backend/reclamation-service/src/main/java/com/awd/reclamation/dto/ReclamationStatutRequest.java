package com.awd.reclamation.dto;

import com.awd.reclamation.entity.StatutReclamation;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Traitement d'une réclamation par l'administration")
public record ReclamationStatutRequest(

        @Schema(example = "RESOLUE")
        @NotNull(message = "Le statut est obligatoire")
        StatutReclamation statut,

        @Schema(example = "Après vérification, votre note a été corrigée à 14.")
        @Size(max = 2000, message = "La réponse ne doit pas dépasser 2000 caractères")
        String reponse
) {
}
