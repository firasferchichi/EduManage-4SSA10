package com.awd.reclamation.dto;

import com.awd.reclamation.entity.CategorieReclamation;
import com.awd.reclamation.entity.Priorite;
import com.awd.reclamation.entity.TypeAuteur;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Données pour créer ou modifier une réclamation")
public record ReclamationRequest(

        @Schema(example = "Erreur dans ma note d'examen")
        @NotBlank(message = "L'objet est obligatoire")
        @Size(min = 5, max = 150, message = "L'objet doit contenir entre 5 et 150 caractères")
        String objet,

        @Schema(example = "Ma note de l'examen de Java est 8 alors que j'ai eu 14 à la correction.")
        @NotBlank(message = "La description est obligatoire")
        @Size(min = 10, max = 2000, message = "La description doit contenir entre 10 et 2000 caractères")
        String description,

        @Schema(example = "NOTE")
        @NotNull(message = "La catégorie est obligatoire")
        CategorieReclamation categorie,

        @Schema(example = "HAUTE", description = "MOYENNE par défaut")
        Priorite priorite,

        @Schema(example = "1")
        @NotNull(message = "L'id de l'auteur est obligatoire")
        @Positive(message = "L'id de l'auteur doit être positif")
        Long auteurId,

        @Schema(example = "ETUDIANT")
        @NotNull(message = "Le type d'auteur est obligatoire")
        TypeAuteur typeAuteur
) {
}
