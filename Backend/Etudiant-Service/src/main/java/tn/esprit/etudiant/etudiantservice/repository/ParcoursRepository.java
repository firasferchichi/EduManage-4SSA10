package tn.esprit.etudiant.etudiantservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.etudiant.etudiantservice.entity.Parcours;

import java.util.List;

public interface ParcoursRepository extends JpaRepository<Parcours, Long> {
    List<Parcours> findByEtudiantId(Long idEtudiant);
}
