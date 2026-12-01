package com.example.evaluation_service.service;

import com.example.evaluation_service.entity.Bulletin;
import java.util.List;

public interface BulletinService {

    Bulletin ajouter(Bulletin bulletin);

    List<Bulletin> afficherTout();

    Bulletin afficherParId(Long id);

    Bulletin modifier(Long id, Bulletin bulletin);

    void supprimer(Long id);

    List<Bulletin> afficherParEtudiant(Long etudiantId);
}