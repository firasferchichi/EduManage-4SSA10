package tn.esprit.cours.coursservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.cours.coursservice.entity.InscriptionCours;

import java.util.List;

public interface InscriptionCoursRepository extends JpaRepository<InscriptionCours, Long> {

    boolean existsByCoursIdAndEtudiantId(Long coursId, Long etudiantId);

    boolean existsByCoursId(Long coursId);

    List<InscriptionCours> findByCoursId(Long coursId);
}
