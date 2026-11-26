package com.awd.enseignant.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "enseignant")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"departement", "disponibilites", "absences"})
public class Enseignant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Matricule interne, unique (ex : ENS-001). */
    @Column(nullable = false, unique = true, length = 30)
    private String matricule;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(length = 30)
    private String telephone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Grade grade;

    @Column(length = 120)
    private String specialite;

    /** Identifiant (claim "sub") du compte Keycloak associé. */
    @Column(name = "keycloak_id", unique = true, length = 64)
    private String keycloakId;

    @Column(nullable = false)
    @Builder.Default
    private boolean actif = true;

    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    /** Un enseignant appartient à un département. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "departement_id", nullable = false)
    private Departement departement;

    /** Un enseignant a plusieurs disponibilités (supprimées avec lui). */
    @OneToMany(mappedBy = "enseignant", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Disponibilite> disponibilites = new ArrayList<>();

    /** Un enseignant a plusieurs absences (supprimées avec lui). */
    @OneToMany(mappedBy = "enseignant", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Absence> absences = new ArrayList<>();

    // ---- Méthodes utilitaires pour garder les deux côtés de la relation cohérents ----

    public void addDisponibilite(Disponibilite d) {
        disponibilites.add(d);
        d.setEnseignant(this);
    }

    public void clearDisponibilites() {
        // orphanRemoval = true : les plages retirées de la liste sont supprimées au flush
        disponibilites.clear();
    }

    public void addAbsence(Absence a) {
        absences.add(a);
        a.setEnseignant(this);
    }
}
