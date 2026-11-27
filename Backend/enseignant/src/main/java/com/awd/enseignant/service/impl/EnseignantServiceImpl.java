package com.awd.enseignant.service.impl;

import com.awd.enseignant.dto.EnseignantRequest;
import com.awd.enseignant.dto.EnseignantResponse;
import com.awd.enseignant.entity.Departement;
import com.awd.enseignant.entity.Enseignant;
import com.awd.enseignant.exception.DuplicateResourceException;
import com.awd.enseignant.exception.ResourceNotFoundException;
import com.awd.enseignant.mapper.EnseignantMapper;
import com.awd.enseignant.repository.DepartementRepository;
import com.awd.enseignant.repository.EnseignantRepository;
import com.awd.enseignant.service.EnseignantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EnseignantServiceImpl implements EnseignantService {

    private final EnseignantRepository enseignantRepository;
    private final DepartementRepository departementRepository;

    @Override
    public EnseignantResponse create(EnseignantRequest request) {
        if (enseignantRepository.existsByMatriculeIgnoreCase(request.matricule().trim())) {
            throw new DuplicateResourceException("Le matricule '" + request.matricule() + "' est déjà utilisé");
        }
        if (enseignantRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new DuplicateResourceException("L'email '" + request.email() + "' est déjà utilisé");
        }
        Departement departement = getDepartement(request.departementId());
        Enseignant saved = enseignantRepository.save(EnseignantMapper.toEntity(request, departement));
        log.info("Enseignant créé : {} {} ({})", saved.getPrenom(), saved.getNom(), saved.getMatricule());
        return EnseignantMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnseignantResponse> search(Long departementId, Boolean actif, String q) {
        String filtre = (q == null || q.isBlank()) ? null : q.trim();
        return enseignantRepository.search(departementId, actif, filtre).stream()
                .map(EnseignantMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EnseignantResponse findById(Long id) {
        return EnseignantMapper.toResponse(getOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public EnseignantResponse findByKeycloakId(String keycloakId) {
        return enseignantRepository.findByKeycloakId(keycloakId)
                .map(EnseignantMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun enseignant lié au compte " + keycloakId));
    }

    @Override
    public EnseignantResponse update(Long id, EnseignantRequest request) {
        Enseignant e = getOrThrow(id);
        if (enseignantRepository.existsByMatriculeIgnoreCaseAndIdNot(request.matricule().trim(), id)) {
            throw new DuplicateResourceException("Le matricule '" + request.matricule() + "' est déjà utilisé");
        }
        if (enseignantRepository.existsByEmailIgnoreCaseAndIdNot(request.email().trim(), id)) {
            throw new DuplicateResourceException("L'email '" + request.email() + "' est déjà utilisé");
        }
        Departement departement = getDepartement(request.departementId());
        EnseignantMapper.update(e, request, departement);
        return EnseignantMapper.toResponse(e);
    }

    @Override
    public EnseignantResponse changerStatut(Long id, boolean actif) {
        Enseignant e = getOrThrow(id);
        e.setActif(actif);
        log.info("Enseignant {} {}", e.getMatricule(), actif ? "activé" : "désactivé");
        return EnseignantMapper.toResponse(e);
    }

    @Override
    public void delete(Long id) {
        Enseignant e = getOrThrow(id);
        // Les disponibilités et absences sont supprimées en cascade (orphanRemoval)
        enseignantRepository.delete(e);
        log.info("Enseignant supprimé : {}", e.getMatricule());
    }

    private Enseignant getOrThrow(Long id) {
        return enseignantRepository.findWithDepartementById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
    }

    private Departement getDepartement(Long id) {
        return departementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Département", id));
    }
}
