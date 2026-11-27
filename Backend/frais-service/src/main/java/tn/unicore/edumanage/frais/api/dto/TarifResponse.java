package tn.unicore.edumanage.frais.api.dto;

import java.math.BigDecimal;

public record TarifResponse(Long id, String libelle, String description, BigDecimal montant, boolean actif) {
}
