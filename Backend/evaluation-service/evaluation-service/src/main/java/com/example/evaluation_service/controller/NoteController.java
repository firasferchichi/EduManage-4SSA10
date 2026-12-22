package com.example.evaluation_service.controller;

import com.example.evaluation_service.config.Roles;
import com.example.evaluation_service.entity.Note;
import com.example.evaluation_service.service.NoteService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService service;

    @PostMapping
    @PreAuthorize(Roles.ADMIN_OR_ENSEIGNANT)
    public ResponseEntity<Note> ajouter(@RequestBody Note note) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.ajouter(note));
    }

    @GetMapping
    @PreAuthorize(Roles.ADMIN_OR_ENSEIGNANT)
    public List<Note> afficherTout() {
        return service.afficherTout();
    }

    @GetMapping("/{id}")
    @PreAuthorize(Roles.CONSULTATION_NOTES)
    public Note afficherParId(@PathVariable Long id) {
        return service.afficherParId(id);
    }

    @GetMapping("/etudiant/{etudiantId}")
    @PreAuthorize(Roles.CONSULTATION_NOTES)
    public List<Note> afficherParEtudiant(
            @PathVariable Long etudiantId) {
        return service.afficherParEtudiant(etudiantId);
    }

    @PutMapping("/{id}")
    @PreAuthorize(Roles.ADMIN_OR_ENSEIGNANT)
    public Note modifier(
            @PathVariable Long id,
            @RequestBody Note note) {
        return service.modifier(id, note);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(Roles.ADMIN)
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}