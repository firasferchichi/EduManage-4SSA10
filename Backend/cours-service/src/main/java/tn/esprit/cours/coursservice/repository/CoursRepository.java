package tn.esprit.cours.coursservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.cours.coursservice.entity.Cours;

import java.util.List;

public interface CoursRepository extends JpaRepository<Cours, Long> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);

    /** SELECT * FROM cours WHERE UPPER(filiere) = UPPER(?) */
    List<Cours> findByFiliereIgnoreCase(String filiere);
}
