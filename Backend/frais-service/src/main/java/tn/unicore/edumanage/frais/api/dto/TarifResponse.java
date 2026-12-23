package tn.unicore.edumanage.frais.api.dto;

import java.math.BigDecimal;

public record TarifResponse(Long id, String libelle, String description, BigDecimal montant, boolean actif,
                            String filiere, String niveau) {
    public TarifResponse(Long id, String libelle, String description, BigDecimal montant, boolean actif) {
        this(id, libelle, description, montant, actif, null, null);
    }
}
