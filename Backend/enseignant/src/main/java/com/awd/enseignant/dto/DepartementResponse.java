package com.awd.enseignant.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Département renvoyé par l'API")
public record DepartementResponse(
        Long id,
        String code,
        String nom,
        String description,
        long nombreEnseignants
) {
}
