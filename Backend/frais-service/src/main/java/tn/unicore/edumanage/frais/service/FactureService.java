package tn.unicore.edumanage.frais.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unicore.edumanage.frais.api.dto.CreatePaiementRequest;
import tn.unicore.edumanage.frais.api.dto.FactureResponse;
import tn.unicore.edumanage.frais.config.NotificationEvent;
import tn.unicore.edumanage.frais.producer.NotificationProducer;
import tn.unicore.edumanage.frais.domain.Facture;
import tn.unicore.edumanage.frais.domain.Paiement;
import tn.unicore.edumanage.frais.domain.StatutFacture;
import tn.unicore.edumanage.frais.repository.FactureRepository;
import tn.unicore.edumanage.frais.repository.PaiementRepository;
import tn.unicore.edumanage.frais.service.error.BusinessConflictException;
import tn.unicore.edumanage.frais.service.error.ResourceNotFoundException;

import java.util.List;

@Service
public class FactureService {
    private final FactureRepository factureRepository;
    private final PaiementRepository paiementRepository;
    private final FacturePdfGenerator pdfGenerator;
    private final NotificationProducer notificationProducer;
    private final DestinataireResolver destinataireResolver;


    public FactureService(FactureRepository factureRepository, PaiementRepository paiementRepository,
                          FacturePdfGenerator pdfGenerator, NotificationProducer notificationProducer, DestinataireResolver destinataireResolver) {
        this.factureRepository = factureRepository;
        this.paiementRepository = paiementRepository;
        this.pdfGenerator = pdfGenerator;
        this.notificationProducer = notificationProducer;
        this.destinataireResolver = destinataireResolver;
    }

    @Transactional(readOnly = true)
    public List<FactureResponse> lister(Long etudiantId) {
        var factures = etudiantId == null
                ? factureRepository.findAllByOrderByIdAsc()
                : factureRepository.findAllByEtudiantIdOrderByIdAsc(etudiantId);
        return factures.stream().map(ApiMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public FactureResponse obtenir(Long id) {
        return ApiMapper.toResponse(trouver(id));
    }

    @Transactional
    public FactureResponse enregistrerPaiement(Long factureId, CreatePaiementRequest request) {
        var facture = factureRepository.findByIdForUpdate(factureId)
                .orElseThrow(() -> new ResourceNotFoundException("Facture " + factureId + " introuvable"));
        if (facture.getStatut() == StatutFacture.ANNULEE) {
            throw new BusinessConflictException("Une facture annulee ne peut pas recevoir de paiement");
        }
        if (request.montant() == null || request.montant().signum() <= 0) {
            throw new BusinessConflictException("Le montant du paiement doit etre positif");
        }
        if (request.montant().compareTo(facture.getMontantRestant()) > 0) {
            throw new BusinessConflictException("Le paiement depasse le montant restant de la facture");
        }

        var paiement = new Paiement(request.montant(), request.methode(), request.reference());
        facture.enregistrerPaiement(paiement);
        paiementRepository.save(paiement);
        factureRepository.save(facture);

        String destinataire = destinataireResolver.resoudre(facture.getEtudiantId());
        if (destinataire != null) {
            notificationProducer.envoyer(new NotificationEvent(
                    destinataire,                      // sub Keycloak
                    "paiement.recu",
                    "Paiement reçu",
                    "Paiement de " + paiement.getMontant() + " DT enregistré pour la facture "
                            + facture.getNumero() + ". Reste à payer : " + facture.getMontantRestant() + " DT.",
                    "IN_APP"));
        }

        return ApiMapper.toResponse(facture);
    }

    @Transactional
    public FactureResponse annuler(Long factureId) {
        var facture = factureRepository.findByIdForUpdate(factureId)
                .orElseThrow(() -> new ResourceNotFoundException("Facture " + factureId + " introuvable"));
        if (facture.getStatut() == StatutFacture.ANNULEE) {
            throw new BusinessConflictException("La facture est deja annulee");
        }
        if (facture.getStatut() == StatutFacture.PAYEE) {
            throw new BusinessConflictException("Une facture payee ne peut pas etre annulee");
        }
        facture.annuler();
        return ApiMapper.toResponse(factureRepository.save(facture));
    }

    @Transactional(readOnly = true)
    public byte[] genererPdf(Long factureId) {
        return pdfGenerator.generer(obtenir(factureId));
    }

    private Facture trouver(Long id) {
        return factureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facture " + id + " introuvable"));
    }
}
