package tn.esprit.etudiant.etudiantservice.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.etudiant.etudiantservice.entity.Etudiant;
import tn.esprit.etudiant.etudiantservice.entity.Parcours;
import tn.esprit.etudiant.etudiantservice.repository.EtudiantRepository;
import tn.esprit.etudiant.etudiantservice.repository.ParcoursRepository;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor

public class EtudiantServiceImpl implements EtudiantService {
    private final EtudiantRepository etudiantRepository;
    private final ParcoursRepository parcoursRepository;

    @Override
    public Etudiant ajouterEtudiant(Etudiant etudiant) {
        return etudiantRepository.save(etudiant);
    }

    @Override
    public Etudiant modifierEtudiant(Etudiant etudiant) {
        return etudiantRepository.save(etudiant);
    }



    @Override
    public void supprimerEtudiant(Long id) {
        Optional<Etudiant> etud= etudiantRepository.findById(id);
        etud.get().setArchive(true);
        etudiantRepository.save(etud.get());
    }
    @Override
    public Etudiant afficherEtudiant(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Etudiant introuvable avec id : " + id));
    }

    @Override
    public List<Etudiant> afficherListeEtudiants() {
        return etudiantRepository.findAll();
    }

    @Override
    public List<Parcours> afficherParcours(Long idEtudiant) {
        return parcoursRepository.findByEtudiantId(idEtudiant);
    }
}
