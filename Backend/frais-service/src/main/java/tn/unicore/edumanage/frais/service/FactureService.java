package tn.unicore.edumanage.frais.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unicore.edumanage.frais.api.dto.CreatePaiementRequest;
import tn.unicore.edumanage.frais.api.dto.FactureResponse;
import tn.unicore.edumanage.frais.domain.Facture;
import tn.unicore.edumanage.frais.domain.Paiement;
import tn.unicore.edumanage.frais.domain.StatutFacture;
import tn.unicore.edumanage.frais.domain.LigneFacture;
import tn.unicore.edumanage.frais.domain.Tarif;
import tn.unicore.edumanage.frais.integration.EtudiantClient;
import tn.unicore.edumanage.frais.integration.FraisEventPublisher;
import tn.unicore.edumanage.frais.integration.EtudiantParcours;
import tn.unicore.edumanage.frais.repository.FactureRepository;
import tn.unicore.edumanage.frais.repository.PaiementRepository;
import tn.unicore.edumanage.frais.repository.TarifRepository;
import tn.unicore.edumanage.frais.service.error.BusinessConflictException;
import tn.unicore.edumanage.frais.service.error.ResourceNotFoundException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.util.UUID;
import java.util.List;
import java.util.Map;

@Service
public class FactureService {
    private final FactureRepository factureRepository;
    private final PaiementRepository paiementRepository;
    private final FacturePdfGenerator pdfGenerator;
    private TarifRepository tarifRepository;
    private EtudiantClient etudiantClient;
    private FraisEventPublisher eventPublisher;
    private BigDecimal montantTarifStandard;

    public FactureService(FactureRepository factureRepository, PaiementRepository paiementRepository,
                          FacturePdfGenerator pdfGenerator) {
        this.factureRepository = factureRepository;
        this.paiementRepository = paiementRepository;
        this.pdfGenerator = pdfGenerator;
        this.montantTarifStandard = new BigDecimal("1000.00");
    }

    @Autowired
    public FactureService(FactureRepository factureRepository, PaiementRepository paiementRepository,
                          FacturePdfGenerator pdfGenerator, TarifRepository tarifRepository,
                          EtudiantClient etudiantClient, FraisEventPublisher eventPublisher,
                          @Value("${frais.standard-tarif-montant:1000.00}") BigDecimal montantTarifStandard) {
        this(factureRepository, paiementRepository, pdfGenerator);
        this.tarifRepository = tarifRepository;
        this.etudiantClient = etudiantClient;
        this.eventPublisher = eventPublisher;
        this.montantTarifStandard = montantTarifStandard == null
                ? new BigDecimal("1000.00")
                : montantTarifStandard.setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public FactureResponse creerFacture(Long etudiantId) {
        if (etudiantId == null || etudiantId <= 0) {
            throw new BusinessConflictException("L'identifiant etudiant est obligatoire");
        }
        if (factureRepository.findAllByEtudiantIdOrderByIdAsc(etudiantId).stream()
                .anyMatch(f -> f.getStatut() != StatutFacture.ANNULEE && f.getStatut() != StatutFacture.PAYEE)) {
            throw new BusinessConflictException("Une facture active existe deja pour cet etudiant");
        }

        EtudiantParcours parcours = null;
        try {
            parcours = etudiantClient == null ? null : etudiantClient.parcours(etudiantId);
        } catch (RuntimeException ignored) {
            parcours = null;
        }

        Tarif tarif = null;
        if (parcours != null && parcours.filiere() != null && parcours.niveau() != null
                && tarifRepository != null) {
            tarif = tarifRepository.findFirstByFiliereIgnoreCaseAndNiveauIgnoreCaseAndActifTrue(
                    parcours.filiere(), parcours.niveau()).orElse(null);
        }

        BigDecimal montantBrut = tarif == null
                ? montantTarifStandard == null ? new BigDecimal("1000.00") : montantTarifStandard
                : tarif.getMontant();
        BigDecimal tauxBourse = parcours == null || parcours.tauxBourse() == null
                ? BigDecimal.ZERO
                : parcours.tauxBourse();
        if (tauxBourse.compareTo(BigDecimal.ONE) > 0) {
            tauxBourse = tauxBourse.divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP);
        }
        tauxBourse = tauxBourse.max(BigDecimal.ZERO).min(BigDecimal.ONE);
        BigDecimal montantNet = montantBrut.multiply(BigDecimal.ONE.subtract(tauxBourse))
                .setScale(2, RoundingMode.HALF_UP);

        var facture = new Facture(genererNumeroUnique(), etudiantId, montantNet);
        if (parcours == null) {
            facture = new Facture(genererNumeroUnique(), etudiantId, montantNet);
            facture.ajouterLigne(new LigneFacture("Scolarite - tarif standard", 1, montantNet, tarif));
            facture.mettreBrouillon();
        } else {
            facture.ajouterLigne(new LigneFacture("Scolarite", 1, montantNet, tarif));
        }
        factureRepository.save(facture);
        if (eventPublisher != null) {
            eventPublisher.inscriptionConfirme(etudiantId);
        }
        return ApiMapper.toResponse(facture);
    }

    @Transactional
    public void recalculerBrouillon(Long etudiantId) {
        for (Facture facture : factureRepository.findAllByEtudiantIdOrderByIdAsc(etudiantId)) {
            if (facture.getStatut() != StatutFacture.BROUILLON) {
                continue;
            }
            try {
                var parcours = etudiantClient == null ? null : etudiantClient.parcours(etudiantId);
                if (parcours == null) {
                    continue;
                }
                var tarif = tarifRepository == null ? null : tarifRepository
                        .findFirstByFiliereIgnoreCaseAndNiveauIgnoreCaseAndActifTrue(
                                parcours.filiere(), parcours.niveau())
                        .orElse(null);
                var brut = tarif == null
                        ? (montantTarifStandard == null ? new BigDecimal("1000.00") : montantTarifStandard)
                        : tarif.getMontant();
                var taux = parcours.tauxBourse() == null ? BigDecimal.ZERO : parcours.tauxBourse();
                if (taux.compareTo(BigDecimal.ONE) > 0) {
                    taux = taux.divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP);
                }
                taux = taux.max(BigDecimal.ZERO).min(BigDecimal.ONE);
                facture.recalculerMontant(brut.multiply(BigDecimal.ONE.subtract(taux)));
                factureRepository.save(facture);
            } catch (RuntimeException ignored) {
                // Keep the invoice in BROUILLON for a later recalculation.
            }
        }
    }

    private String genererNumeroUnique() {
        String numero;
        do {
            numero = "FAC-" + Year.now() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (factureRepository.existsByNumero(numero));
        return numero;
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
        if (eventPublisher != null) {
            eventPublisher.paiementRecu(Map.of(
                    "factureId", factureId,
                    "etudiantId", facture.getEtudiantId(),
                    "montant", request.montant().toString(),
                    "reference", request.reference() == null ? "" : request.reference()));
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
