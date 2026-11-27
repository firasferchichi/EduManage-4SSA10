package tn.unicore.edumanage.frais.api.dto;

import tn.unicore.edumanage.frais.domain.StatutFacture;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record FactureResponse(Long id, String numero, Long etudiantId, Instant dateEmission,
                              BigDecimal montantTotal, BigDecimal montantPaye, BigDecimal montantRestant,
                              StatutFacture statut, List<LigneFactureResponse> lignes,
                              List<PaiementResponse> paiements) {
    public FactureResponse {
        lignes = List.copyOf(lignes);
        paiements = List.copyOf(paiements);
    }
}
