package tn.esprit.cours.coursservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.cours.coursservice.entity.Seance;
import tn.esprit.cours.coursservice.service.SeanceService;

import java.util.List;

@RestController
@RequestMapping("/api/seances")
@RequiredArgsConstructor
public class SeanceController {

    private final SeanceService seanceService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Seance create(@Valid @RequestBody Seance seance) {
        return seanceService.create(seance);
    }

    @GetMapping
    public List<Seance> getAll() {
        return seanceService.getAll();
    }

    @GetMapping("/{id}")
    public Seance getById(@PathVariable Long id) {
        return seanceService.getById(id);
    }

    @PutMapping("/{id}")
    public Seance update(@PathVariable Long id, @Valid @RequestBody Seance seance) {
        return seanceService.update(id, seance);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        seanceService.delete(id);
    }

    @PatchMapping("/{id}/confirmer")
    public Seance confirmer(@PathVariable Long id) {
        return seanceService.confirmer(id);
    }

    @PatchMapping("/{id}/annuler")
    public Seance annuler(@PathVariable Long id) {
        return seanceService.annuler(id);
    }
}
