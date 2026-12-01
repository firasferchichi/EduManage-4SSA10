package com.awd.reclamation.config;

import com.awd.reclamation.entity.*;
import com.awd.reclamation.repository.ReclamationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Données de démonstration : insérées seulement si la collection est vide.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ReclamationRepository reclamationRepository;

    @Override
    public void run(String... args) {
        if (reclamationRepository.count() > 0) {
            return;
        }
        String annee = String.valueOf(LocalDateTime.now().getYear());

        reclamationRepository.saveAll(List.of(
                Reclamation.builder()
                        .reference("REC-" + annee + "-0001")
                        .objet("Erreur dans ma note de Java")
                        .description("Ma note de l'examen de Java affichée est 8 alors que la copie corrigée indique 14.")
                        .categorie(CategorieReclamation.NOTE)
                        .priorite(Priorite.HAUTE)
                        .statut(StatutReclamation.EN_ATTENTE)
                        .auteurId(1L).typeAuteur(TypeAuteur.ETUDIANT)
                        .build(),
                Reclamation.builder()
                        .reference("REC-" + annee + "-0002")
                        .objet("Vidéoprojecteur en panne salle B12")
                        .description("Le vidéoprojecteur de la salle B12 ne s'allume plus depuis lundi, impossible de faire cours.")
                        .categorie(CategorieReclamation.TECHNIQUE)
                        .priorite(Priorite.URGENTE)
                        .statut(StatutReclamation.EN_COURS)
                        .auteurId(1L).typeAuteur(TypeAuteur.ENSEIGNANT)
                        .reponse("Technicien prévenu, intervention demain matin.")
                        .build(),
                Reclamation.builder()
                        .reference("REC-" + annee + "-0003")
                        .objet("Facture de frais en double")
                        .description("J'ai reçu deux factures identiques pour les frais d'inscription du semestre 1.")
                        .categorie(CategorieReclamation.FINANCIERE)
                        .priorite(Priorite.MOYENNE)
                        .statut(StatutReclamation.RESOLUE)
                        .auteurId(2L).typeAuteur(TypeAuteur.ETUDIANT)
                        .reponse("La facture en double a été annulée.")
                        .dateCloture(LocalDateTime.now())
                        .build()
        ));
        log.info("3 réclamations de démonstration insérées dans MongoDB");
    }
}
