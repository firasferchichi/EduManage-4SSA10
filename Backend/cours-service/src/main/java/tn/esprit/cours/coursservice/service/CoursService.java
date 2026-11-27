package tn.esprit.cours.coursservice.service;

import tn.esprit.cours.coursservice.entity.Cours;

import java.util.List;

public interface CoursService {

    Cours create(Cours cours);

    List<Cours> getAll();

    List<Cours> getByFiliere(String filiere);

    Cours getById(Long id);

    Cours update(Long id, Cours cours);

    void delete(Long id);
}
