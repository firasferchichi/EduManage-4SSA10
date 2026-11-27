package tn.esprit.etudiant.etudiantservice.service;

import tn.esprit.etudiant.etudiantservice.entity.Parcours;

import java.util.List;

public interface ParcoursService {

    Parcours ajouterParcours(Parcours parcours);

    Parcours modifierParcours(Parcours parcours);

    Parcours afficherParcours(Long id);

    void supprimerParcours(Long id);

    List<Parcours> afficherListeParcours();
}
