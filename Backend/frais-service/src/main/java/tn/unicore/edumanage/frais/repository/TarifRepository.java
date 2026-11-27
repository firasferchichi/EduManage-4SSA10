package tn.unicore.edumanage.frais.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.unicore.edumanage.frais.domain.Tarif;

import java.util.List;

public interface TarifRepository extends JpaRepository<Tarif, Long> {
    List<Tarif> findAllByOrderByIdAsc();
}
