package tn.esprit.etudiant.etudiantservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Etudiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cin;
    private String matricule;
    private String nom;
    private String prenom;

    private LocalDate dateNaissance;

    @Enumerated(EnumType.STRING)
    private Sexe sexe;

    private String telephone;
    private String email;
    private String adresse;

    @Enumerated(EnumType.STRING)
    private StatutInscription statut;

    private boolean archive;

    @OneToMany(mappedBy = "etudiant", cascade = CascadeType.ALL)
    private List<Parcours> parcours = new ArrayList<>();

    @OneToMany(mappedBy = "etudiant", cascade = CascadeType.ALL)
    private List<Tuteur> tuteurs = new ArrayList<>();
}