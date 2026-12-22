package com.example.evaluation_service.controller;

import com.example.evaluation_service.config.Roles;
import com.example.evaluation_service.entity.Evaluation;
import com.example.evaluation_service.service.EvaluationService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService service;

    @PostMapping
    @PreAuthorize(Roles.ADMIN_OR_ENSEIGNANT)
    public ResponseEntity<Evaluation> ajouter(
            @RequestBody Evaluation evaluation) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.ajouter(evaluation));
    }

    @GetMapping
    @PreAuthorize(Roles.CONSULTATION_NOTES)
    public List<Evaluation> afficherTout() {
        return service.afficherTout();
    }

    @GetMapping("/{id}")
    @PreAuthorize(Roles.CONSULTATION_NOTES)
    public Evaluation afficherParId(@PathVariable Long id) {
        return service.afficherParId(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize(Roles.ADMIN_OR_ENSEIGNANT)
    public Evaluation modifier(
            @PathVariable Long id,
            @RequestBody Evaluation evaluation) {
        return service.modifier(id, evaluation);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(Roles.ADMIN)
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}