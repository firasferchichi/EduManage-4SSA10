package tn.unicore.edumanage.frais.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.unicore.edumanage.frais.domain.Facture;

import java.util.List;
import java.util.Optional;

public interface FactureRepository extends JpaRepository<Facture, Long> {
    List<Facture> findAllByOrderByIdAsc();

    List<Facture> findAllByEtudiantIdOrderByIdAsc(Long etudiantId);

    boolean existsByNumero(String numero);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Facture f where f.id = :id")
    Optional<Facture> findByIdForUpdate(@Param("id") Long id);
}
