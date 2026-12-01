package com.example.evaluation_service.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "bulletins")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Bulletin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long etudiantId;

    private String semestre;

    private String anneeUniversitaire;

    private Double moyenneGenerale;

    private String mention;

    private LocalDate dateGeneration;
}
