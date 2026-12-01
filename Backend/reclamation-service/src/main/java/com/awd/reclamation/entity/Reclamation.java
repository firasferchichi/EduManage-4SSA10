package com.awd.reclamation.entity;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Document MongoDB de la collection "reclamations".
 * Les enums sont stockés sous forme de texte (ex : "EN_ATTENTE").
 */
@Document(collection = "reclamations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Reclamation {

    /** ObjectId MongoDB, ex : 674c1f2e8a1b2c3d4e5f6a7b */
    @Id
    private String id;

    /** Référence lisible, ex : REC-2026-0001 (générée à la création). */
    @Indexed(unique = true)
    private String reference;

    private String objet;

    private String description;

    private CategorieReclamation categorie;

    private Priorite priorite;

    @Indexed
    private StatutReclamation statut;

    /** Id de l'étudiant ou de l'enseignant dans son microservice (pas de lien direct entre bases). */
    private Long auteurId;

    private TypeAuteur typeAuteur;

    /** Réponse de l'administration lors du traitement. */
    private String reponse;

    @CreatedDate
    private LocalDateTime dateCreation;

    @LastModifiedDate
    private LocalDateTime dateModification;

    private LocalDateTime dateCloture;
}
