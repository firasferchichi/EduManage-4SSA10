package tn.esprit.etudiant.etudiantservice.service;

import tn.esprit.etudiant.etudiantservice.entity.Etudiant;
import tn.esprit.etudiant.etudiantservice.entity.Parcours;

import java.util.List;

public interface EtudiantService {

    Etudiant ajouterEtudiant(Etudiant etudiant);

    Etudiant modifierEtudiant(Etudiant etudiant);

    Etudiant afficherEtudiant(Long id);

    void supprimerEtudiant(Long id);

    List<Etudiant> afficherListeEtudiants();

    List<Parcours> afficherParcours(Long idEtudiant);
}
