package tn.unicore.edumanage.frais.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "paiements")
public class Paiement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Size(max = 40)
    @Column(length = 40)
    private String methode;

    @Size(max = 100)
    @Column(length = 100)
    private String reference;

    @Column(name = "date_paiement", nullable = false)
    private Instant datePaiement = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "facture_id", nullable = false)
    private Facture facture;

    protected Paiement() {
    }

    public Paiement(BigDecimal montant, String methode, String reference) {
        this.montant = montant;
        this.methode = methode;
        this.reference = reference;
    }

    void setFacture(Facture facture) {
        this.facture = facture;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public String getMethode() {
        return methode;
    }

    public String getReference() {
        return reference;
    }

    public Instant getDatePaiement() {
        return datePaiement;
    }
}
