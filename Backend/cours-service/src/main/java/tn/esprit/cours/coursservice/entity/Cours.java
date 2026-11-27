package tn.esprit.cours.coursservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Entity
@Table(name = "cours")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le code du cours est obligatoire")
    @Column(nullable = false, unique = true)
    private String code;

    @NotBlank(message = "L'intitulé est obligatoire")
    @Column(nullable = false)
    private String intitule;

    @NotBlank(message = "La filière est obligatoire")
    @Column(nullable = false)
    private String filiere;

    @NotBlank(message = "Le niveau est obligatoire")
    @Column(nullable = false)
    private String niveau;

    @NotNull(message = "Le coefficient est obligatoire")
    @Positive(message = "Le coefficient doit être strictement positif")
    @Column(nullable = false)
    private Double coefficient;

    @NotNull(message = "Le volume horaire est obligatoire")
    @Positive(message = "Le volume horaire doit être strictement positif")
    @Column(nullable = false)
    private Integer volumeHoraire;

    /**
     * Référence vers un enseignant géré par un AUTRE microservice.
     * On stocke uniquement son id (pas de relation JPA).
     * Peut être null si aucun enseignant n'est encore affecté.
     */
    @Positive(message = "L'id de l'enseignant doit être strictement positif")
    private Long enseignantId;
}
