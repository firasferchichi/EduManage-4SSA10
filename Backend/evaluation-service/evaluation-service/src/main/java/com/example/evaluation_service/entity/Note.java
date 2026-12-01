
package com.example.evaluation_service.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

@Entity
@Table(
        name = "notes",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"evaluation_id", "etudiant_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluation_id", nullable = false)
    private Evaluation evaluation;

    @Column(name = "etudiant_id", nullable = false)
    private Long etudiantId;

    private Double valeur;

    private String appreciation;

    private LocalDate dateSaisie;
}
