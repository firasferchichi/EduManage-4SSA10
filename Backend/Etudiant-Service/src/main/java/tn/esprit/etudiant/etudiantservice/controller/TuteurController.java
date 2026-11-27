package tn.esprit.etudiant.etudiantservice.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.etudiant.etudiantservice.entity.Tuteur;
import tn.esprit.etudiant.etudiantservice.service.TuteurService;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/Tuteur")
public class TuteurController {
    private final TuteurService tuteurService;

    @GetMapping("/afficheTuteur/{id}")
    public Tuteur afficheTuteur(@PathVariable Long id){
        return tuteurService.afficherTuteur(id);
    }

    @GetMapping("/afficheListTuteur")
    public List<Tuteur> afficheListTuteur(){
        return tuteurService.afficherListeTuteurs();
    }

    @PostMapping("/ajoutTuteur")
    public Tuteur ajouterTuteur(@RequestBody Tuteur tuteur){
        return tuteurService.ajouterTuteur(tuteur);
    }

    @PutMapping("/modifierTuteur")
    public Tuteur modifierTuteur(@RequestBody Tuteur tuteur){
        return tuteurService.modifierTuteur(tuteur);
    }

    @DeleteMapping("/supprimeTuteur/{id}")
    public void supprimeTuteur(@PathVariable Long id){
        tuteurService.supprimerTuteur(id);
    }
}
