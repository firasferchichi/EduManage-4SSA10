package com.awd.enseignant.dto;

import com.awd.enseignant.entity.Grade;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Enseignant renvoyé par l'API")
public record EnseignantResponse(
        Long id,
        String matricule,
        String nom,
        String prenom,
        String nomComplet,
        String email,
        String telephone,
        Grade grade,
        String specialite,
        String keycloakId,
        boolean actif,
        LocalDateTime dateCreation,
        Long departementId,
        String departementCode,
        String departementNom
) {
}
