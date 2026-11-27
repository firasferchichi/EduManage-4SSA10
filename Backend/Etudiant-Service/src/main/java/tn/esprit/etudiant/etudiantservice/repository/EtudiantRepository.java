package tn.esprit.etudiant.etudiantservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.etudiant.etudiantservice.entity.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
}
