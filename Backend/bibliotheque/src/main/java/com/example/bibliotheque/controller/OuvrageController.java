package com.example.bibliotheque.controller;

import com.example.bibliotheque.entity.Exemplaire;
import com.example.bibliotheque.entity.Ouvrage;
import com.example.bibliotheque.service.CatalogueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/ouvrages")
@RequiredArgsConstructor
public class OuvrageController {

    private final CatalogueService service;

    @GetMapping
    public List<Ouvrage> rechercher(@RequestParam(required = false) String titre) {
        return service.rechercher(titre);
    }

    @PostMapping
    public ResponseEntity<Ouvrage> creer(@RequestBody Ouvrage o) {
        Ouvrage saved = service.creerOuvrage(o);
        return ResponseEntity.created(URI.create("/api/ouvrages/" + saved.getId())).body(saved);
    }

    @PostMapping("/{id}/exemplaires")
    public ResponseEntity<Exemplaire> ajouterExemplaire(@PathVariable Long id, @RequestBody Exemplaire e) {
        Exemplaire saved = service.ajouterExemplaire(id, e);
        return ResponseEntity.created(URI.create("/api/exemplaires/" + saved.getId())).body(saved);
    }
}