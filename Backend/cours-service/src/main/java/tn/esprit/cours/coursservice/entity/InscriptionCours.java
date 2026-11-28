package tn.esprit.cours.coursservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(
        name = "inscription_cours",
        // Un étudiant ne peut être inscrit qu'une seule fois à un même cours
        uniqueConstraints = @UniqueConstraint(
                name = "uk_inscription_cours_etudiant",
                columnNames = {"cours_id", "etudiant_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InscriptionCours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cours_id", nullable = false)
    private Cours cours;

    /** Référence vers un étudiant géré par le microservice étudiant (id seulement). */
    @Column(name = "etudiant_id", nullable = false)
    private Long etudiantId;

    @Column(nullable = false)
    private LocalDate dateInscription;

    /** Exécuté automatiquement par JPA juste avant l'INSERT. */
    @PrePersist
    void onCreate() {
        if (dateInscription == null) {
            dateInscription = LocalDate.now();
        }
    }
}
