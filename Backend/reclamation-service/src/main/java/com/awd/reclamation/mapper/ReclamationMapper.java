package com.awd.reclamation.mapper;

import com.awd.reclamation.dto.ReclamationRequest;
import com.awd.reclamation.dto.ReclamationResponse;
import com.awd.reclamation.entity.Priorite;
import com.awd.reclamation.entity.Reclamation;

public final class ReclamationMapper {

    private ReclamationMapper() {
    }

    public static Reclamation toEntity(ReclamationRequest request) {
        Reclamation r = new Reclamation();
        update(r, request);
        return r;
    }

    /** Copie les champs modifiables par l'auteur (le statut et la réponse passent par /statut). */
    public static void update(Reclamation r, ReclamationRequest request) {
        r.setObjet(request.objet().trim());
        r.setDescription(request.description().trim());
        r.setCategorie(request.categorie());
        r.setPriorite(request.priorite() != null ? request.priorite() : Priorite.MOYENNE);
        r.setAuteurId(request.auteurId());
        r.setTypeAuteur(request.typeAuteur());
    }

    public static ReclamationResponse toResponse(Reclamation r) {
        return new ReclamationResponse(
                r.getId(),
                r.getReference(),
                r.getObjet(),
                r.getDescription(),
                r.getCategorie(),
                r.getPriorite(),
                r.getStatut(),
                r.getAuteurId(),
                r.getTypeAuteur(),
                r.getReponse(),
                r.getDateCreation(),
                r.getDateModification(),
                r.getDateCloture()
        );
    }
}
