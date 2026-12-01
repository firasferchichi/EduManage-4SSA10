package com.example.evaluation_service.service;

import com.example.evaluation_service.entity.Evaluation;
import java.util.List;

public interface EvaluationService {

    Evaluation ajouter(Evaluation evaluation);

    List<Evaluation> afficherTout();

    Evaluation afficherParId(Long id);

    Evaluation modifier(Long id, Evaluation evaluation);

    void supprimer(Long id);
}