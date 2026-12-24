package com.awd.reclamation.service.impl;

import com.awd.reclamation.client.DestinataireResolver;
import com.awd.reclamation.dto.NotificationEvent;
import com.awd.reclamation.dto.ReclamationRequest;
import com.awd.reclamation.dto.ReclamationResponse;
import com.awd.reclamation.dto.ReclamationStatutRequest;
import com.awd.reclamation.entity.Reclamation;
import com.awd.reclamation.entity.StatutReclamation;
import com.awd.reclamation.entity.TypeAuteur;
import com.awd.reclamation.exception.BusinessException;
import com.awd.reclamation.exception.DuplicateResourceException;
import com.awd.reclamation.exception.ResourceNotFoundException;
import com.awd.reclamation.mapper.ReclamationMapper;
import com.awd.reclamation.producer.NotificationProducer;
import com.awd.reclamation.repository.ReclamationRepository;
import com.awd.reclamation.service.ReclamationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReclamationServiceImpl implements ReclamationService {

    private static final Sort PLUS_RECENTES = Sort.by(Sort.Direction.DESC, "dateCreation");
    private final DestinataireResolver destinataireResolver;

    private final ReclamationRepository reclamationRepository;
    private final NotificationProducer notificationProducer;

    @Override
    public ReclamationResponse create(ReclamationRequest request) {
        Reclamation r = ReclamationMapper.toEntity(request);
        r.setStatut(StatutReclamation.EN_ATTENTE);
        r.setReference(genererReference());
        Reclamation saved = reclamationRepository.save(r);
        log.info("Réclamation créée : {} ({} #{})", saved.getReference(), saved.getTypeAuteur(), saved.getAuteurId());

        String destinataire = destinataireResolver.resoudre(saved.getAuteurId());
        if (destinataire != null) {
            notificationProducer.envoyer(new NotificationEvent(
                    destinataire,
                    "reclamation.deposee",
                    "Réclamation reçue",
                    "Votre réclamation " + saved.getReference() + " a bien été enregistrée.",
                    "IN_APP"));
        }

        return ReclamationMapper.toResponse(saved);
    }

    @Override
    public List<ReclamationResponse> findAll(StatutReclamation statut) {
        List<Reclamation> list = (statut == null)
                ? reclamationRepository.findAll(PLUS_RECENTES)
                : reclamationRepository.findByStatut(statut, PLUS_RECENTES);
        return list.stream().map(ReclamationMapper::toResponse).toList();
    }

    @Override
    public ReclamationResponse findById(String id) {
        return ReclamationMapper.toResponse(getOrThrow(id));
    }

    @Override
    public ReclamationResponse findByReference(String reference) {
        return reclamationRepository.findByReference(reference.trim().toUpperCase())
                .map(ReclamationMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Réclamation introuvable (référence = " + reference + ")"));
    }

    @Override
    public List<ReclamationResponse> findByAuteur(TypeAuteur typeAuteur, Long auteurId) {
        return reclamationRepository.findByAuteurIdAndTypeAuteur(auteurId, typeAuteur, PLUS_RECENTES).stream()
                .map(ReclamationMapper::toResponse)
                .toList();
    }

    @Override
    public ReclamationResponse update(String id, ReclamationRequest request) {
        Reclamation r = getOrThrow(id);
        if (r.getStatut() != StatutReclamation.EN_ATTENTE) {
            throw new DuplicateResourceException(
                    "La réclamation " + r.getReference() + " est " + r.getStatut() + " : elle ne peut plus être modifiée");
        }
        ReclamationMapper.update(r, request);
        return ReclamationMapper.toResponse(reclamationRepository.save(r));
    }

    @Override
    public ReclamationResponse changerStatut(String id, ReclamationStatutRequest request) {
        Reclamation r = getOrThrow(id);
        StatutReclamation nouveau = request.statut();

        if (r.getStatut().estCloturee()) {
            throw new DuplicateResourceException(
                    "La réclamation " + r.getReference() + " est déjà clôturée (" + r.getStatut() + ")");
        }
        if (nouveau == StatutReclamation.EN_ATTENTE) {
            throw new BusinessException("Une réclamation ne peut pas revenir au statut EN_ATTENTE");
        }
        boolean reponseVide = request.reponse() == null || request.reponse().isBlank();
        if (nouveau.estCloturee() && reponseVide) {
            throw new BusinessException("Une réponse est obligatoire pour clôturer une réclamation (" + nouveau + ")");
        }

        r.setStatut(nouveau);
        if (!reponseVide) {
            r.setReponse(request.reponse().trim());
        }
        if (nouveau.estCloturee()) {
            r.setDateCloture(LocalDateTime.now());
        }
        Reclamation saved = reclamationRepository.save(r);
        log.info("Réclamation {} : statut → {}", saved.getReference(), nouveau);

        String destinataire = destinataireResolver.resoudre(saved.getAuteurId());
        if (destinataire != null) {
            notificationProducer.envoyer(new NotificationEvent(
                    destinataire,
                    "reclamation.traitee",
                    "Réclamation " + saved.getReference() + " : " + nouveau,
                    construireContenu(saved, nouveau),
                    "IN_APP"));
        }
        return ReclamationMapper.toResponse(saved);
    }
    private String construireContenu(Reclamation r, StatutReclamation statut) {
        String base = "Votre réclamation " + r.getReference() + " est passée au statut " + statut + ".";
        return (r.getReponse() == null || r.getReponse().isBlank())
                ? base
                : base + " Réponse : " + r.getReponse();
    }

    @Override
    public void delete(String id) {
        Reclamation r = getOrThrow(id);
        reclamationRepository.delete(r);
        log.info("Réclamation supprimée : {}", r.getReference());
    }

    private Reclamation getOrThrow(String id) {
        return reclamationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réclamation", id));
    }

    /** REC-2026-0001, REC-2026-0002... (numérotation remise à zéro chaque année). */
    private String genererReference() {
        String prefix = "REC-" + Year.now().getValue() + "-";
        int suivant = reclamationRepository.findTopByReferenceStartingWithOrderByReferenceDesc(prefix)
                .map(last -> Integer.parseInt(last.getReference().substring(prefix.length())) + 1)
                .orElse(1);
        return prefix + String.format("%04d", suivant);
    }
}
