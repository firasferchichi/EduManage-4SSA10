package com.awd.enseignant.service.impl;

import com.awd.enseignant.dto.DepartementRequest;
import com.awd.enseignant.dto.DepartementResponse;
import com.awd.enseignant.entity.Departement;
import com.awd.enseignant.exception.DuplicateResourceException;
import com.awd.enseignant.exception.ResourceNotFoundException;
import com.awd.enseignant.mapper.EnseignantMapper;
import com.awd.enseignant.repository.DepartementRepository;
import com.awd.enseignant.repository.EnseignantRepository;
import com.awd.enseignant.service.DepartementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class DepartementServiceImpl implements DepartementService {

    private final DepartementRepository departementRepository;
    private final EnseignantRepository enseignantRepository;

    @Override
    public DepartementResponse create(DepartementRequest request) {
        if (departementRepository.existsByCodeIgnoreCase(request.code().trim())) {
            throw new DuplicateResourceException("Le code département '" + request.code() + "' existe déjà");
        }
        Departement saved = departementRepository.save(EnseignantMapper.toEntity(request));
        log.info("Département créé : {} ({})", saved.getNom(), saved.getCode());
        return EnseignantMapper.toResponse(saved, 0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartementResponse> findAll() {
        return departementRepository.findAll(Sort.by("nom")).stream()
                .map(d -> EnseignantMapper.toResponse(d, enseignantRepository.countByDepartementId(d.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartementResponse findById(Long id) {
        Departement d = getOrThrow(id);
        return EnseignantMapper.toResponse(d, enseignantRepository.countByDepartementId(id));
    }

    @Override
    public DepartementResponse update(Long id, DepartementRequest request) {
        Departement d = getOrThrow(id);
        if (departementRepository.existsByCodeIgnoreCaseAndIdNot(request.code().trim(), id)) {
            throw new DuplicateResourceException("Le code département '" + request.code() + "' existe déjà");
        }
        EnseignantMapper.update(d, request);
        return EnseignantMapper.toResponse(d, enseignantRepository.countByDepartementId(id));
    }

    @Override
    public void delete(Long id) {
        Departement d = getOrThrow(id);
        long nb = enseignantRepository.countByDepartementId(id);
        if (nb > 0) {
            throw new DuplicateResourceException(
                    "Impossible de supprimer le département '" + d.getNom() + "' : " + nb + " enseignant(s) y sont rattachés");
        }
        departementRepository.delete(d);
        log.info("Département supprimé : {}", d.getCode());
    }

    private Departement getOrThrow(Long id) {
        return departementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Département", id));
    }
}
