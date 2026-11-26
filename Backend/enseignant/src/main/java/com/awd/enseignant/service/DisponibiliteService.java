package com.awd.enseignant.service;

import com.awd.enseignant.dto.DisponibiliteRequest;
import com.awd.enseignant.dto.DisponibiliteResponse;

import java.util.List;

public interface DisponibiliteService {

    List<DisponibiliteResponse> findByEnseignant(Long enseignantId);

    /** Remplace toutes les disponibilités de l'enseignant (PUT). */
    List<DisponibiliteResponse> remplacer(Long enseignantId, List<DisponibiliteRequest> requests);
}
