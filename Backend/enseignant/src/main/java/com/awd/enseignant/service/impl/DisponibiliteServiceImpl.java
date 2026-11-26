package com.awd.enseignant.service.impl;

import com.awd.enseignant.dto.DisponibiliteRequest;
import com.awd.enseignant.dto.DisponibiliteResponse;
import com.awd.enseignant.entity.Disponibilite;
import com.awd.enseignant.entity.Enseignant;
import com.awd.enseignant.exception.BusinessException;
import com.awd.enseignant.exception.ResourceNotFoundException;
import com.awd.enseignant.mapper.EnseignantMapper;
import com.awd.enseignant.repository.DisponibiliteRepository;
import com.awd.enseignant.repository.EnseignantRepository;
import com.awd.enseignant.service.DisponibiliteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DisponibiliteServiceImpl implements DisponibiliteService {

    private static final Comparator<Disponibilite> ORDRE =
            Comparator.comparing(Disponibilite::getJour).thenComparing(Disponibilite::getHeureDebut);

    private final EnseignantRepository enseignantRepository;
    private final DisponibiliteRepository disponibiliteRepository;

    @Override
    @Transactional(readOnly = true)
    public List<DisponibiliteResponse> findByEnseignant(Long enseignantId) {
        verifierEnseignant(enseignantId);
        return disponibiliteRepository.findByEnseignantId(enseignantId).stream()
                .sorted(ORDRE)
                .map(EnseignantMapper::toResponse)
                .toList();
    }

    @Override
    public List<DisponibiliteResponse> remplacer(Long enseignantId, List<DisponibiliteRequest> requests) {
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", enseignantId));

        List<Disponibilite> nouvelles = new ArrayList<>();
        for (DisponibiliteRequest r : requests) {
            if (!r.heureFin().isAfter(r.heureDebut())) {
                throw new BusinessException("Plage invalide le " + r.jour() + " : l'heure de fin doit être après l'heure de début");
            }
            nouvelles.add(EnseignantMapper.toEntity(r));
        }
        verifierChevauchements(nouvelles);

        enseignant.clearDisponibilites();
        enseignantRepository.flush(); // supprime les anciennes plages avant d'insérer les nouvelles
        nouvelles.forEach(enseignant::addDisponibilite);
        enseignantRepository.saveAndFlush(enseignant);

        return enseignant.getDisponibilites().stream()
                .sorted(ORDRE)
                .map(EnseignantMapper::toResponse)
                .toList();
    }

    /** Deux plages du même jour ne doivent pas se chevaucher. */
    private void verifierChevauchements(List<Disponibilite> plages) {
        List<Disponibilite> triees = plages.stream().sorted(ORDRE).toList();
        for (int i = 1; i < triees.size(); i++) {
            Disponibilite prev = triees.get(i - 1);
            Disponibilite cur = triees.get(i);
            if (prev.getJour() == cur.getJour() && cur.getHeureDebut().isBefore(prev.getHeureFin())) {
                throw new BusinessException("Les plages du " + cur.getJour() + " se chevauchent ("
                        + prev.getHeureDebut() + "-" + prev.getHeureFin() + " et "
                        + cur.getHeureDebut() + "-" + cur.getHeureFin() + ")");
            }
        }
    }

    private void verifierEnseignant(Long id) {
        if (!enseignantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Enseignant", id);
        }
    }
}
