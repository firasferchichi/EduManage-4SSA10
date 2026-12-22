package tn.esprit.cours.coursservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.esprit.cours.coursservice.config.Roles;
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
    @PreAuthorize(Roles.ADMIN)
    public Salle create(@Valid @RequestBody Salle salle) {
        return salleService.create(salle);
    }

    @GetMapping
    @PreAuthorize(Roles.TOUS)
    public List<Salle> getAll() {
        return salleService.getAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize(Roles.TOUS)
    public Salle getById(@PathVariable Long id) {
        return salleService.getById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize(Roles.ADMIN)
    public Salle update(@PathVariable Long id, @Valid @RequestBody Salle salle) {
        return salleService.update(id, salle);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204
    @PreAuthorize(Roles.ADMIN)
    public void delete(@PathVariable Long id) {
        salleService.delete(id);
    }
}
