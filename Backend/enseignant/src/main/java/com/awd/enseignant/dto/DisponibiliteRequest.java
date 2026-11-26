package com.awd.enseignant.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Schema(description = "Plage de disponibilité hebdomadaire")
public record DisponibiliteRequest(

        @Schema(example = "MONDAY")
        @NotNull(message = "Le jour est obligatoire")
        DayOfWeek jour,

        @Schema(type = "string", example = "08:30")
        @NotNull(message = "L'heure de début est obligatoire")
        @JsonFormat(pattern = "HH:mm")
        LocalTime heureDebut,

        @Schema(type = "string", example = "12:00")
        @NotNull(message = "L'heure de fin est obligatoire")
        @JsonFormat(pattern = "HH:mm")
        LocalTime heureFin
) {
}
