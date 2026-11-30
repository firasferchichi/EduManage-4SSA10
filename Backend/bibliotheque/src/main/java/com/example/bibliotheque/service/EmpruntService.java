package com.example.bibliotheque.service;

import com.example.bibliotheque.entity.Emprunt;
import com.example.bibliotheque.entity.Exemplaire;
import com.example.bibliotheque.entity.StatutEmprunt;
import com.example.bibliotheque.repository.EmpruntRepository;
import com.example.bibliotheque.repository.ExemplaireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmpruntService {

    private final ExemplaireRepository exemplaireRepo;
    private final EmpruntRepository empruntRepo;

    @Transactional
    public Emprunt creer(Emprunt e) {
        Exemplaire ex = exemplaireRepo.findById(e.getExemplaire().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exemplaire introuvable"));
        if (!ex.isDisponible()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Exemplaire déjà emprunté");
        }
        ex.setDisponible(false);
        e.setId(null);
        e.setExemplaire(ex);
        e.setDateEmprunt(LocalDate.now());
        e.setDateRetourPrevue(LocalDate.now().plusDays(14));
        e.setStatut(StatutEmprunt.EN_COURS);
        return empruntRepo.save(e);
    }

    @Transactional
    public Emprunt retour(Long id) {
        Emprunt e = empruntRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Emprunt introuvable"));
        if (e.getStatut() == StatutEmprunt.RETOURNE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Emprunt déjà retourné");
        }
        e.setStatut(StatutEmprunt.RETOURNE);
        e.setDateRetourEffective(LocalDate.now());
        e.getExemplaire().setDisponible(true);
        return e;
    }

    public List<Emprunt> retards() {
        return empruntRepo.findByStatutAndDateRetourPrevueBefore(
                StatutEmprunt.EN_COURS, LocalDate.now());
    }
}