package tn.esprit.etudiant.etudiantservice.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.etudiant.etudiantservice.entity.Parcours;
import tn.esprit.etudiant.etudiantservice.service.ParcoursService;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/Parcours")
public class ParcoursController {
    private final ParcoursService parcoursService;

    @GetMapping("/afficheParcours/{id}")
    public Parcours afficheParcours(@PathVariable Long id){
        return parcoursService.afficherParcours(id);
    }

    @GetMapping("/afficheListParcours")
    public List<Parcours>  afficheListParcours(){
        return parcoursService.afficherListeParcours();
    }

    @PostMapping("/ajoutParcours")
    public Parcours ajouterParcours(@RequestBody Parcours parcours){
        return parcoursService.ajouterParcours(parcours);
    }

    @PutMapping("/modifierParcours")
    public Parcours modifierParcours(@RequestBody Parcours parcours){
        return parcoursService.modifierParcours(parcours);
    }

    @DeleteMapping("/supprimeParcours/{id}")
    public void supprimeParcours(@PathVariable Long id){
        parcoursService.supprimerParcours(id);
    }
}
