package tn.esprit.cours.coursservice.service;

import tn.esprit.cours.coursservice.entity.InscriptionCours;

import java.util.List;

public interface InscriptionCoursService {

    InscriptionCours inscrire(Long coursId, Long etudiantId);

    List<InscriptionCours> getByCours(Long coursId);
}
