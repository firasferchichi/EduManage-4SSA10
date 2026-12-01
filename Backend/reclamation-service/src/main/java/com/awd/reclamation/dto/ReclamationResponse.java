package com.awd.reclamation.dto;

import com.awd.reclamation.entity.CategorieReclamation;
import com.awd.reclamation.entity.Priorite;
import com.awd.reclamation.entity.StatutReclamation;
import com.awd.reclamation.entity.TypeAuteur;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Réclamation renvoyée par l'API")
public record ReclamationResponse(
        String id,
        String reference,
        String objet,
        String description,
        CategorieReclamation categorie,
        Priorite priorite,
        StatutReclamation statut,
        Long auteurId,
        TypeAuteur typeAuteur,
        String reponse,
        LocalDateTime dateCreation,
        LocalDateTime dateModification,
        LocalDateTime dateCloture
) {
}
