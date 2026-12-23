package tn.unicore.edumanage.frais.service;

import tn.unicore.edumanage.frais.api.dto.FactureResponse;
import tn.unicore.edumanage.frais.api.dto.LigneFactureResponse;
import tn.unicore.edumanage.frais.api.dto.PaiementResponse;
import tn.unicore.edumanage.frais.api.dto.TarifResponse;
import tn.unicore.edumanage.frais.domain.Facture;
import tn.unicore.edumanage.frais.domain.LigneFacture;
import tn.unicore.edumanage.frais.domain.Paiement;
import tn.unicore.edumanage.frais.domain.Tarif;

public final class ApiMapper {
    private ApiMapper() {
    }

    public static TarifResponse toResponse(Tarif tarif) {
        return new TarifResponse(tarif.getId(), tarif.getLibelle(), tarif.getDescription(),
                tarif.getMontant(), tarif.isActif(), tarif.getFiliere(), tarif.getNiveau());
    }

    public static FactureResponse toResponse(Facture facture) {
        var lignes = facture.getLignes().stream().map(ApiMapper::toResponse).toList();
        var paiements = facture.getPaiements().stream().map(ApiMapper::toResponse).toList();
        return new FactureResponse(facture.getId(), facture.getNumero(), facture.getEtudiantId(),
                facture.getDateEmission(), facture.getMontantTotal(), facture.getMontantPaye(),
                facture.getMontantRestant(), facture.getStatut(), lignes, paiements);
    }

    private static LigneFactureResponse toResponse(LigneFacture ligne) {
        return new LigneFactureResponse(ligne.getId(), ligne.getTarif() == null ? null : ligne.getTarif().getId(),
                ligne.getLibelle(), ligne.getQuantite(), ligne.getPrixUnitaire(), ligne.getMontant());
    }

    private static PaiementResponse toResponse(Paiement paiement) {
        return new PaiementResponse(paiement.getId(), paiement.getMontant(), paiement.getMethode(),
                paiement.getReference(), paiement.getDatePaiement());
    }
}
