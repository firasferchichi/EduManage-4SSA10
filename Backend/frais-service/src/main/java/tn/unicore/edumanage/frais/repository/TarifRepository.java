package tn.unicore.edumanage.frais.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.unicore.edumanage.frais.domain.Tarif;

import java.util.List;
import java.util.Optional;

public interface TarifRepository extends JpaRepository<Tarif, Long> {
    List<Tarif> findAllByOrderByIdAsc();

    Optional<Tarif> findFirstByFiliereIgnoreCaseAndNiveauIgnoreCaseAndActifTrue(String filiere, String niveau);
}
