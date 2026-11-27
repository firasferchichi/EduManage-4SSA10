package tn.esprit.cours.coursservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Entity
@Table(name = "salle")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Salle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le code de la salle est obligatoire")
    @Column(nullable = false, unique = true)
    private String code;

    @NotNull(message = "La capacité est obligatoire")
    @Positive(message = "La capacité doit être strictement positive")
    @Column(nullable = false)
    private Integer capacite;

    @NotBlank(message = "Le bâtiment est obligatoire")
    @Column(nullable = false)
    private String batiment;
}
