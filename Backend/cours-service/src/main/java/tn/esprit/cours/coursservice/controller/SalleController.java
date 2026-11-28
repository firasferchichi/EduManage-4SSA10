package tn.esprit.cours.coursservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.cours.coursservice.entity.Salle;
import tn.esprit.cours.coursservice.service.SalleService;

import java.util.List;

@RestController
@RequestMapping("/api/salles")
@RequiredArgsConstructor
public class SalleController {

    private final SalleService salleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // 201
    public Salle create(@Valid @RequestBody Salle salle) {
        return salleService.create(salle);
    }

    @GetMapping
    public List<Salle> getAll() {
        return salleService.getAll();
    }

    @GetMapping("/{id}")
    public Salle getById(@PathVariable Long id) {
        return salleService.getById(id);
    }

    @PutMapping("/{id}")
    public Salle update(@PathVariable Long id, @Valid @RequestBody Salle salle) {
        return salleService.update(id, salle);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204
    public void delete(@PathVariable Long id) {
        salleService.delete(id);
    }
}
