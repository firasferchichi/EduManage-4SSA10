package com.awd.enseignant.service.impl;

import com.awd.enseignant.dto.AbsenceRequest;
import com.awd.enseignant.dto.AbsenceResponse;
import com.awd.enseignant.entity.Absence;
import com.awd.enseignant.entity.Enseignant;
import com.awd.enseignant.exception.BusinessException;
import com.awd.enseignant.exception.DuplicateResourceException;
import com.awd.enseignant.exception.ResourceNotFoundException;
import com.awd.enseignant.mapper.EnseignantMapper;
import com.awd.enseignant.repository.AbsenceRepository;
import com.awd.enseignant.repository.EnseignantRepository;
import com.awd.enseignant.service.AbsenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AbsenceServiceImpl implements AbsenceService {

    private final EnseignantRepository enseignantRepository;
    private final AbsenceRepository absenceRepository;

    @Override
    public AbsenceResponse declarer(Long enseignantId, AbsenceRequest request) {
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", enseignantId));

        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new BusinessException("La date de fin doit être égale ou postérieure à la date de début");
        }
        if (absenceRepository.existsByEnseignantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                enseignantId, request.dateFin(), request.dateDebut())) {
            throw new DuplicateResourceException("Une absence est déjà déclarée sur cette période");
        }

        Absence absence = EnseignantMapper.toEntity(request);
        enseignant.addAbsence(absence);
        Absence saved = absenceRepository.save(absence);

        // Étape suivante du projet : publier ici l'événement RabbitMQ "enseignant.absent"
        // (consommé par cours et notification).
        log.info("Absence déclarée pour {} du {} au {}", enseignant.getMatricule(), saved.getDateDebut(), saved.getDateFin());
        return EnseignantMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AbsenceResponse> findByEnseignant(Long enseignantId) {
        if (!enseignantRepository.existsById(enseignantId)) {
            throw new ResourceNotFoundException("Enseignant", enseignantId);
        }
        return absenceRepository.findByEnseignantIdOrderByDateDebutDesc(enseignantId).stream()
                .map(EnseignantMapper::toResponse)
                .toList();
    }

    @Override
    public AbsenceResponse justifier(Long enseignantId, Long absenceId, boolean justifiee) {
        Absence a = getOrThrow(enseignantId, absenceId);
        a.setJustifiee(justifiee);
        return EnseignantMapper.toResponse(a);
    }

    @Override
    public void delete(Long enseignantId, Long absenceId) {
        Absence a = getOrThrow(enseignantId, absenceId);
        a.getEnseignant().getAbsences().remove(a);
        absenceRepository.delete(a);
    }

    private Absence getOrThrow(Long enseignantId, Long absenceId) {
        return absenceRepository.findByIdAndEnseignantId(absenceId, enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Absence", absenceId));
    }
}
