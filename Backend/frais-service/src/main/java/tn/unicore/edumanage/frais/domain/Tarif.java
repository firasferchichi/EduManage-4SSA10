package tn.unicore.edumanage.frais.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Entity
@Table(name = "tarifs")
public class Tarif {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String libelle;

    @Size(max = 500)
    @Column(length = 500)
    private String description;

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false)
    private boolean actif = true;

    @Size(max = 120)
    @Column(length = 120)
    private String filiere;

    @Size(max = 40)
    @Column(length = 40)
    private String niveau;

    protected Tarif() {
    }

    public Tarif(String libelle, String description, BigDecimal montant, boolean actif) {
        this(libelle, description, montant, actif, null, null);
    }

    public Tarif(String libelle, String description, BigDecimal montant, boolean actif, String filiere, String niveau) {
        this.libelle = libelle;
        this.description = description;
        this.montant = montant;
        this.actif = actif;
        this.filiere = filiere;
        this.niveau = niveau;
    }

    public Long getId() {
        return id;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public boolean isActif() {
        return actif;
    }

    public String getFiliere() {
        return filiere;
    }

    public String getNiveau() {
        return niveau;
    }
}
