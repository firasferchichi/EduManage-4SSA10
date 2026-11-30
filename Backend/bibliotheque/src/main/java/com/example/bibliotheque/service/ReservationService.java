package com.example.bibliotheque.service;

import com.example.bibliotheque.entity.Ouvrage;
import com.example.bibliotheque.entity.Reservation;
import com.example.bibliotheque.entity.StatutReservation;
import com.example.bibliotheque.repository.OuvrageRepository;
import com.example.bibliotheque.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepo;
    private final OuvrageRepository ouvrageRepo;

    public Reservation creer(Reservation r) {
        Ouvrage o = ouvrageRepo.findById(r.getOuvrage().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ouvrage introuvable"));
        r.setId(null);
        r.setOuvrage(o);
        r.setDateReservation(LocalDateTime.now());
        r.setStatut(StatutReservation.EN_ATTENTE);
        return reservationRepo.save(r);
    }
}