package com.awd.enseignant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Activation / désactivation d'un enseignant")
public record EnseignantStatutRequest(
        @Schema(example = "false")
        @NotNull(message = "Le statut est obligatoire")
        Boolean actif
) {
}
