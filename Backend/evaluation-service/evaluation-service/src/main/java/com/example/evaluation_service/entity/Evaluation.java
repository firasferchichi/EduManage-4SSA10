package com.example.evaluation_service.entity;



import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "evaluations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeEvaluation type;

    private LocalDate dateEvaluation;

    private Double coefficient;

    private Double bareme;

    // IDs appartenant aux autres microservices
    private Long coursId;

    private Long enseignantId;

    @Enumerated(EnumType.STRING)
    private StatutEvaluation statut = StatutEvaluation.BROUILLON;

    @OneToMany(
            mappedBy = "evaluation",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Note> notes = new ArrayList<>();
}

