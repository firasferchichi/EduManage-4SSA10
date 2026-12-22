package com.example.bibliotheque.controller;

import com.example.bibliotheque.config.Roles;
import com.example.bibliotheque.entity.Emprunt;
import com.example.bibliotheque.service.EmpruntService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/emprunts")
@RequiredArgsConstructor
public class EmpruntController {

    private final EmpruntService service;

    @PostMapping
    @PreAuthorize(Roles.ADMIN_OR_BIBLIO)
    public ResponseEntity<Emprunt> creer(@RequestBody Emprunt e) {
        Emprunt saved = service.creer(e);
        return ResponseEntity.created(URI.create("/api/emprunts/" + saved.getId())).body(saved);
    }

    @PatchMapping("/{id}/retour")
    @PreAuthorize(Roles.ADMIN_OR_BIBLIO)
    public Emprunt retour(@PathVariable Long id) {
        return service.retour(id);
    }

    @GetMapping("/retards")
    @PreAuthorize(Roles.ADMIN_OR_BIBLIO)
    public List<Emprunt> retards() {
        return service.retards();
    }
}