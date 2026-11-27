package tn.unicore.edumanage.frais.api.dto;

import java.math.BigDecimal;

public record LigneFactureResponse(Long id, Long tarifId, String libelle, Integer quantite,
                                   BigDecimal prixUnitaire, BigDecimal montant) {
}
