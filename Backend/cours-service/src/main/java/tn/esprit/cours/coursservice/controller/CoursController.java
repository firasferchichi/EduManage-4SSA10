package tn.esprit.cours.coursservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.cours.coursservice.dto.InscriptionRequest;
import tn.esprit.cours.coursservice.entity.Cours;
import tn.esprit.cours.coursservice.entity.InscriptionCours;
import tn.esprit.cours.coursservice.service.CoursService;
import tn.esprit.cours.coursservice.service.InscriptionCoursService;

import java.util.List;

@RestController
@RequestMapping("/api/cours")
@RequiredArgsConstructor
public class CoursController {

    private final CoursService coursService;
    private final InscriptionCoursService inscriptionCoursService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cours create(@Valid @RequestBody Cours cours) {
        return coursService.create(cours);
    }

    /** GET /api/cours  ou  GET /api/cours?filiere=GL */
    @GetMapping
    public List<Cours> getAll(@RequestParam(required = false) String filiere) {
        if (filiere != null && !filiere.isBlank()) {
            return coursService.getByFiliere(filiere);
        }
        return coursService.getAll();
    }

    @GetMapping("/{id}")
    public Cours getById(@PathVariable Long id) {
        return coursService.getById(id);
    }

    @PutMapping("/{id}")
    public Cours update(@PathVariable Long id, @Valid @RequestBody Cours cours) {
        return coursService.update(id, cours);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        coursService.delete(id);
    }

    // ---------- Inscriptions ----------

    @PostMapping("/{id}/inscriptions")
    @ResponseStatus(HttpStatus.CREATED)
    public InscriptionCours inscrire(@PathVariable Long id, @Valid @RequestBody InscriptionRequest request) {
        return inscriptionCoursService.inscrire(id, request.etudiantId());
    }

    @GetMapping("/{id}/inscriptions")
    public List<InscriptionCours> getInscriptions(@PathVariable Long id) {
        return inscriptionCoursService.getByCours(id);
    }
}
