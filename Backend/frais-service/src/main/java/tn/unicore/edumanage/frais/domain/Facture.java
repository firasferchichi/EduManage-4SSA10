package tn.unicore.edumanage.frais.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "factures", uniqueConstraints = @UniqueConstraint(name = "uk_facture_numero", columnNames = "numero"))
public class Facture {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String numero;

    @NotNull
    @Positive
    @Column(name = "etudiant_id", nullable = false)
    private Long etudiantId;

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "montant_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantTotal;

    @NotNull
    @Digits(integer = 10, fraction = 2)
    @Column(name = "montant_paye", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantPaye = BigDecimal.ZERO;

    @NotNull
    @Digits(integer = 10, fraction = 2)
    @Column(name = "montant_restant", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantRestant;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private StatutFacture statut = StatutFacture.EN_ATTENTE;

    @Column(name = "date_emission", nullable = false)
    private Instant dateEmission = Instant.now();

    @OneToMany(mappedBy = "facture", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneFacture> lignes = new ArrayList<>();

    @OneToMany(mappedBy = "facture", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Paiement> paiements = new ArrayList<>();

    protected Facture() {
    }

    public Facture(String numero, Long etudiantId, BigDecimal montantTotal) {
        this.numero = numero;
        this.etudiantId = etudiantId;
        this.montantTotal = montantTotal;
        this.montantRestant = montantTotal;
    }

    public void enregistrerPaiement(Paiement paiement) {
        paiement.setFacture(this);
        paiements.add(paiement);
        montantPaye = montantPaye.add(paiement.getMontant());
        montantRestant = montantTotal.subtract(montantPaye);
        statut = montantRestant.signum() == 0 ? StatutFacture.PAYEE : StatutFacture.PARTIELLEMENT_PAYEE;
    }

    public void ajouterLigne(LigneFacture ligne) {
        ligne.setFacture(this);
        lignes.add(ligne);
    }

    public void ajouterPenalite(BigDecimal montant) {
        if (montant == null || montant.signum() <= 0) {
            return;
        }
        var ligne = new LigneFacture("Penalite de retard", 1, montant.setScale(2, java.math.RoundingMode.HALF_UP), null);
        ligne.setFacture(this);
        lignes.add(ligne);
        montantTotal = montantTotal.add(ligne.getMontant()).setScale(2, java.math.RoundingMode.HALF_UP);
        montantRestant = montantTotal.subtract(montantPaye).setScale(2, java.math.RoundingMode.HALF_UP);
        if (statut != StatutFacture.PAYEE && statut != StatutFacture.ANNULEE) {
            statut = montantPaye.signum() == 0 ? StatutFacture.EN_ATTENTE : StatutFacture.PARTIELLEMENT_PAYEE;
        }
    }

    public void annuler() {
        statut = StatutFacture.ANNULEE;
    }

    public void mettreBrouillon() {
        statut = StatutFacture.BROUILLON;
    }

    public void recalculerMontant(BigDecimal montantTotal) {
        this.montantTotal = montantTotal.setScale(2, java.math.RoundingMode.HALF_UP);
        this.montantRestant = this.montantTotal.subtract(this.montantPaye)
                .setScale(2, java.math.RoundingMode.HALF_UP);
        if (this.montantRestant.signum() == 0) {
            this.statut = StatutFacture.PAYEE;
        } else if (this.montantPaye.signum() > 0) {
            this.statut = StatutFacture.PARTIELLEMENT_PAYEE;
        } else {
            this.statut = StatutFacture.EN_ATTENTE;
        }
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public BigDecimal getMontantPaye() {
        return montantPaye;
    }

    public BigDecimal getMontantRestant() {
        return montantRestant;
    }

    public StatutFacture getStatut() {
        return statut;
    }

    public Instant getDateEmission() {
        return dateEmission;
    }

    public List<LigneFacture> getLignes() {
        return Collections.unmodifiableList(lignes);
    }

    public List<Paiement> getPaiements() {
        return Collections.unmodifiableList(paiements);
    }
}
