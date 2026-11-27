package tn.unicore.edumanage.frais.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.unicore.edumanage.frais.domain.Paiement;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
}
