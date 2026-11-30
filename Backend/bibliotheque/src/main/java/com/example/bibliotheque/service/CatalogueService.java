package com.example.bibliotheque.service;

import com.example.bibliotheque.entity.Exemplaire;
import com.example.bibliotheque.entity.Ouvrage;
import com.example.bibliotheque.repository.ExemplaireRepository;
import com.example.bibliotheque.repository.OuvrageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogueService {

    private final OuvrageRepository ouvrageRepo;
    private final ExemplaireRepository exemplaireRepo;

    public List<Ouvrage> rechercher(String titre) {
        return ouvrageRepo.findByTitreContainingIgnoreCase(titre == null ? "" : titre);
    }

    public Ouvrage creerOuvrage(Ouvrage o) {
        o.setId(null);
        return ouvrageRepo.save(o);
    }

    public Exemplaire ajouterExemplaire(Long ouvrageId, Exemplaire e) {
        Ouvrage o = ouvrageRepo.findById(ouvrageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ouvrage introuvable"));
        e.setId(null);
        e.setOuvrage(o);
        return exemplaireRepo.save(e);
    }
}