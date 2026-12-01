package com.example.evaluation_service.controller;

import com.example.evaluation_service.entity.Note;
import com.example.evaluation_service.service.NoteService;

import lombok.RequiredArgsConstructor;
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
    public ResponseEntity<Note> ajouter(@RequestBody Note note) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.ajouter(note));
    }

    @GetMapping
    public List<Note> afficherTout() {
        return service.afficherTout();
    }

    @GetMapping("/{id}")
    public Note afficherParId(@PathVariable Long id) {
        return service.afficherParId(id);
    }

    @GetMapping("/etudiant/{etudiantId}")
    public List<Note> afficherParEtudiant(
            @PathVariable Long etudiantId) {
        return service.afficherParEtudiant(etudiantId);
    }

    @PutMapping("/{id}")
    public Note modifier(
            @PathVariable Long id,
            @RequestBody Note note) {
        return service.modifier(id, note);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}