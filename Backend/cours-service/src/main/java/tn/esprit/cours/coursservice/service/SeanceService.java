package tn.esprit.cours.coursservice.service;

import tn.esprit.cours.coursservice.entity.Seance;

import java.util.List;

public interface SeanceService {

    Seance create(Seance seance);

    List<Seance> getAll();

    Seance getById(Long id);

    Seance update(Long id, Seance seance);

    void delete(Long id);

    Seance confirmer(Long id);

    Seance annuler(Long id);
}
