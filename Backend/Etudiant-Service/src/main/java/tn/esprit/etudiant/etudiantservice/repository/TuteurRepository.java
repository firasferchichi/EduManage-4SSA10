package tn.esprit.etudiant.etudiantservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.etudiant.etudiantservice.entity.Tuteur;

import java.util.List;

public interface TuteurRepository extends JpaRepository<Tuteur, Long> {

    List<Tuteur> findByEtudiantId(Long idEtudiant);

}
