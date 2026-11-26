package com.awd.enseignant.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Schema(description = "Plage de disponibilité renvoyée par l'API")
public record DisponibiliteResponse(
        Long id,
        DayOfWeek jour,
        @Schema(type = "string", example = "08:30")
        @JsonFormat(pattern = "HH:mm")
        LocalTime heureDebut,
        @Schema(type = "string", example = "12:00")
        @JsonFormat(pattern = "HH:mm")
        LocalTime heureFin
) {
}
