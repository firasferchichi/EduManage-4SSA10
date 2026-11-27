package tn.esprit.cours.coursservice.service;

import tn.esprit.cours.coursservice.entity.Salle;

import java.util.List;

public interface SalleService {

    Salle create(Salle salle);

    List<Salle> getAll();

    Salle getById(Long id);

    Salle update(Long id, Salle salle);

    void delete(Long id);
}
