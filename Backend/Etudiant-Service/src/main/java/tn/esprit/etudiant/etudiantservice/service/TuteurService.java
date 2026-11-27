package tn.esprit.etudiant.etudiantservice.service;

import tn.esprit.etudiant.etudiantservice.entity.Tuteur;

import java.util.List;

public interface TuteurService {
    Tuteur ajouterTuteur(Tuteur tuteur);

    Tuteur modifierTuteur(Tuteur tuteur);

    Tuteur afficherTuteur(Long id);

    void supprimerTuteur(Long id);

    List<Tuteur> afficherListeTuteurs();

}
