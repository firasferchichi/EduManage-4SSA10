package tn.unicore.edumanage.frais.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PaiementResponse(Long id, BigDecimal montant, String methode, String reference, Instant datePaiement) {
}
