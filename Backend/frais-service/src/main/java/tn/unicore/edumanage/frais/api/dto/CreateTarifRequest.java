package tn.unicore.edumanage.frais.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateTarifRequest(
        @NotBlank @Size(max = 120) String libelle,
        @Size(max = 500) String description,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal montant,
        boolean actif,
        @Size(max = 120) String filiere,
        @Size(max = 40) String niveau
) {
    public CreateTarifRequest(String libelle, String description, BigDecimal montant, boolean actif) {
        this(libelle, description, montant, actif, null, null);
    }
}
