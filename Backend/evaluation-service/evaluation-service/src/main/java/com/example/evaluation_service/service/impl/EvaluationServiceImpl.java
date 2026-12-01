package com.example.evaluation_service.service.impl;

import com.example.evaluation_service.entity.Evaluation;
import com.example.evaluation_service.repository.EvaluationRepository;
import com.example.evaluation_service.service.EvaluationService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluationServiceImpl implements EvaluationService {

    private final EvaluationRepository repository;

    @Override
    public Evaluation ajouter(Evaluation evaluation) {
        return repository.save(evaluation);
    }

    @Override
    public List<Evaluation> afficherTout() {
        return repository.findAll();
    }

    @Override
    public Evaluation afficherParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Evaluation introuvable : " + id
                ));
    }

    @Override
    public Evaluation modifier(Long id, Evaluation nouvelle) {
        Evaluation ancienne = afficherParId(id);

        ancienne.setTitre(nouvelle.getTitre());
        ancienne.setDescription(nouvelle.getDescription());
        ancienne.setType(nouvelle.getType());
        ancienne.setDateEvaluation(nouvelle.getDateEvaluation());
        ancienne.setCoefficient(nouvelle.getCoefficient());
        ancienne.setBareme(nouvelle.getBareme());
        ancienne.setCoursId(nouvelle.getCoursId());
        ancienne.setEnseignantId(nouvelle.getEnseignantId());
        ancienne.setStatut(nouvelle.getStatut());

        return repository.save(ancienne);
    }

    @Override
    public void supprimer(Long id) {
        repository.delete(afficherParId(id));
    }
}