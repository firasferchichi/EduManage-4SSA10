package com.example.evaluation_service.controller;

import com.example.evaluation_service.entity.Bulletin;
import com.example.evaluation_service.service.BulletinService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/bulletins")
@RequiredArgsConstructor
public class BulletinController {

    private final BulletinService service;

    @PostMapping
    public ResponseEntity<Bulletin> ajouter(
            @RequestBody Bulletin bulletin) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.ajouter(bulletin));
    }

    @GetMapping
    public List<Bulletin> afficherTout() {
        return service.afficherTout();
    }

    @GetMapping("/{id}")
    public Bulletin afficherParId(@PathVariable Long id) {
        return service.afficherParId(id);
    }

    @GetMapping("/etudiant/{etudiantId}")
    public List<Bulletin> afficherParEtudiant(
            @PathVariable Long etudiantId) {
        return service.afficherParEtudiant(etudiantId);
    }

    @PutMapping("/{id}")
    public Bulletin modifier(
            @PathVariable Long id,
            @RequestBody Bulletin bulletin) {
        return service.modifier(id, bulletin);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}