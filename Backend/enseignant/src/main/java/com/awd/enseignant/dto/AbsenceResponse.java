package com.awd.enseignant.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Absence renvoyée par l'API")
public record AbsenceResponse(
        Long id,
        Long enseignantId,
        LocalDate dateDebut,
        LocalDate dateFin,
        long nombreJours,
        String motif,
        boolean justifiee,
        LocalDateTime dateDeclaration
) {
}
