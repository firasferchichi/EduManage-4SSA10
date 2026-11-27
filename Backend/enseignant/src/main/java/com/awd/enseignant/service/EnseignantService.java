package com.awd.enseignant.service;

import com.awd.enseignant.dto.EnseignantRequest;
import com.awd.enseignant.dto.EnseignantResponse;

import java.util.List;

public interface EnseignantService {

    EnseignantResponse create(EnseignantRequest request);

    /** Recherche ; tous les paramètres sont optionnels. */
    List<EnseignantResponse> search(Long departementId, Boolean actif, String q);

    EnseignantResponse findById(Long id);

    EnseignantResponse findByKeycloakId(String keycloakId);

    EnseignantResponse update(Long id, EnseignantRequest request);

    EnseignantResponse changerStatut(Long id, boolean actif);

    void delete(Long id);
}
