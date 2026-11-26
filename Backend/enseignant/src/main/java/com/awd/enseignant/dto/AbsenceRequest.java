package com.awd.enseignant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Déclaration d'une absence")
public record AbsenceRequest(

        @Schema(example = "2026-12-10")
        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,

        @Schema(example = "2026-12-11")
        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,

        @Schema(example = "Congé maladie")
        @NotBlank(message = "Le motif est obligatoire")
        @Size(max = 255, message = "Le motif ne doit pas dépasser 255 caractères")
        String motif,

        @Schema(example = "true")
        Boolean justifiee
) {
}
