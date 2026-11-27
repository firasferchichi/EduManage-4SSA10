package com.awd.enseignant.dto;

import com.awd.enseignant.entity.Grade;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Données pour créer ou modifier un enseignant")
public record EnseignantRequest(

        @Schema(example = "ENS-005")
        @NotBlank(message = "Le matricule est obligatoire")
        @Size(max = 30, message = "Le matricule ne doit pas dépasser 30 caractères")
        String matricule,

        @Schema(example = "Jlassi")
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 60, message = "Le nom ne doit pas dépasser 60 caractères")
        String nom,

        @Schema(example = "Doua")
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 60, message = "Le prénom ne doit pas dépasser 60 caractères")
        String prenom,

        @Schema(example = "doua.jlassi@edumanage.tn")
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email n'est pas valide")
        @Size(max = 120)
        String email,

        @Schema(example = "+216 20 123 456")
        @Pattern(regexp = "^$|^[+0-9 ()-]{8,20}$", message = "Le numéro de téléphone n'est pas valide")
        String telephone,

        @Schema(example = "MAITRE_ASSISTANT")
        @NotNull(message = "Le grade est obligatoire")
        Grade grade,

        @Schema(example = "Architecture microservices")
        @Size(max = 120)
        String specialite,

        @Schema(description = "Identifiant du compte Keycloak (claim sub), optionnel", example = "8f4e2c1a-...")
        @Size(max = 64)
        String keycloakId,

        @Schema(description = "Actif par défaut si non renseigné", example = "true")
        Boolean actif,

        @Schema(example = "1")
        @NotNull(message = "Le département est obligatoire")
        Long departementId
) {
}
