package tn.esprit.cours.coursservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.cours.coursservice.entity.Seance;

public interface SeanceRepository extends JpaRepository<Seance, Long> {

    boolean existsByCoursId(Long coursId);

    boolean existsBySalleId(Long salleId);
}
