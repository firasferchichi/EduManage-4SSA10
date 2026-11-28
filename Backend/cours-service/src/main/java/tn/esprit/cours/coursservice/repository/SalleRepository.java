package tn.esprit.cours.coursservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.cours.coursservice.entity.Salle;

public interface SalleRepository extends JpaRepository<Salle, Long> {

    boolean existsByCode(String code);

    /** Utile pour la modification : existe-t-il une AUTRE salle avec ce code ? */
    boolean existsByCodeAndIdNot(String code, Long id);
}
