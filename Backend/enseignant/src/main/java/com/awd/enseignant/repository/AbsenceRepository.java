package com.awd.enseignant.repository;

import com.awd.enseignant.entity.Absence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AbsenceRepository extends JpaRepository<Absence, Long> {

    List<Absence> findByEnseignantIdOrderByDateDebutDesc(Long enseignantId);

    Optional<Absence> findByIdAndEnseignantId(Long id, Long enseignantId);

    /**
     * Vrai si une absence existante chevauche la période [debut, fin].
     * Deux périodes se chevauchent si existant.debut <= fin ET existant.fin >= debut.
     */
    boolean existsByEnseignantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Long enseignantId, LocalDate fin, LocalDate debut);
}
