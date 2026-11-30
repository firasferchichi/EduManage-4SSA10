
package com.example.bibliotheque.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;


@Entity
@Getter
@Setter
@NoArgsConstructor

public class Ouvrage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String isbn;

    @Column(nullable = false)
    private String titre;

    private String auteur;
    private String categorie;
    private Integer anneeEdition;


    @JsonIgnore
    @OneToMany(mappedBy = "ouvrage", cascade = CascadeType.ALL)
    private List<Exemplaire> exemplaires = new ArrayList<>();
}
