package com.awd.enseignant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Données pour créer ou modifier un département")
public record DepartementRequest(

        @Schema(example = "INFO")
        @NotBlank(message = "Le code est obligatoire")
        @Size(max = 20, message = "Le code ne doit pas dépasser 20 caractères")
        String code,

        @Schema(example = "Informatique")
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String nom,

        @Schema(example = "Génie logiciel, réseaux, data")
        @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
        String description
) {
}
