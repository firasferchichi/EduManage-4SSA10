package tn.esprit.etudiant.etudiantservice.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.etudiant.etudiantservice.entity.Etudiant;
import tn.esprit.etudiant.etudiantservice.entity.Parcours;
import tn.esprit.etudiant.etudiantservice.service.EtudiantService;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/Etudiant")
public class EtudiantController {

    private final EtudiantService etudiantService;

    @PostMapping("/ajoutEtudiant")
    public Etudiant ajouterEtudiant(@RequestBody Etudiant etudiant) {
        return etudiantService.ajouterEtudiant(etudiant);
    }

    @PutMapping("/modifierEtudiant")
    public Etudiant modifierEtudiant(@RequestBody Etudiant etudiant) {
        return etudiantService.modifierEtudiant(etudiant);
    }

    @GetMapping("/afficheEtudiant/{id}")
    public Etudiant afficherEtudiant(@PathVariable Long id) {
        return etudiantService.afficherEtudiant(id);
    }

    @GetMapping("/afficheListEtudiant")
    public List<Etudiant> afficherListEtudiant() {
        return etudiantService.afficherListeEtudiants();
    }

    @GetMapping("/afficherParcours/{id}")
    public List<Parcours> afficherParcours(@PathVariable Long id) {
        return etudiantService.afficherParcours(id);
    }

    @DeleteMapping("/archiverEtudiant/{id}")
    public void supprimerEtudiant(@PathVariable Long id) {
        etudiantService.supprimerEtudiant(id);
    }

}
