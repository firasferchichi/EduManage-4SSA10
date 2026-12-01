package com.awd.reclamation.service;

import com.awd.reclamation.dto.ReclamationRequest;
import com.awd.reclamation.dto.ReclamationResponse;
import com.awd.reclamation.dto.ReclamationStatutRequest;
import com.awd.reclamation.entity.StatutReclamation;
import com.awd.reclamation.entity.TypeAuteur;

import java.util.List;

public interface ReclamationService {

    ReclamationResponse create(ReclamationRequest request);

    List<ReclamationResponse> findAll(StatutReclamation statut);

    ReclamationResponse findById(String id);

    ReclamationResponse findByReference(String reference);

    List<ReclamationResponse> findByAuteur(TypeAuteur typeAuteur, Long auteurId);

    ReclamationResponse update(String id, ReclamationRequest request);

    ReclamationResponse changerStatut(String id, ReclamationStatutRequest request);

    void delete(String id);
}
