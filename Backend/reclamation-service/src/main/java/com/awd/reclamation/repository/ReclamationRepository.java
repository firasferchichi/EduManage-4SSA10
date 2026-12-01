package com.awd.reclamation.repository;

import com.awd.reclamation.entity.Reclamation;
import com.awd.reclamation.entity.StatutReclamation;
import com.awd.reclamation.entity.TypeAuteur;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReclamationRepository extends MongoRepository<Reclamation, String> {

    List<Reclamation> findByStatut(StatutReclamation statut, Sort sort);

    List<Reclamation> findByAuteurIdAndTypeAuteur(Long auteurId, TypeAuteur typeAuteur, Sort sort);

    Optional<Reclamation> findByReference(String reference);

    Optional<Reclamation> findTopByReferenceStartingWithOrderByReferenceDesc(String prefix);
}
