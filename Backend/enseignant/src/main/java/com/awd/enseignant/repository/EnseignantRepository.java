package com.awd.enseignant.repository;

import com.awd.enseignant.entity.Enseignant;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    boolean existsByMatriculeIgnoreCase(String matricule);

    boolean existsByMatriculeIgnoreCaseAndIdNot(String matricule, Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    long countByDepartementId(Long departementId);

    @EntityGraph(attributePaths = "departement")
    Optional<Enseignant> findWithDepartementById(Long id);

    @EntityGraph(attributePaths = "departement")
    Optional<Enseignant> findByKeycloakId(String keycloakId);

    /**
     * Recherche multi-critères. Chaque paramètre est optionnel (null = pas de filtre).
     * q cherche dans le nom, le prénom, le matricule et l'email.
     */
    @EntityGraph(attributePaths = "departement")
    @Query("""
            SELECT e FROM Enseignant e
            WHERE (:departementId IS NULL OR e.departement.id = :departementId)
              AND (:actif IS NULL OR e.actif = :actif)
              AND (:q IS NULL
                   OR LOWER(e.nom)       LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(e.prenom)    LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(e.matricule) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(e.email)     LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY e.nom ASC, e.prenom ASC
            """)
    List<Enseignant> search(@Param("departementId") Long departementId,
                            @Param("actif") Boolean actif,
                            @Param("q") String q);
}
