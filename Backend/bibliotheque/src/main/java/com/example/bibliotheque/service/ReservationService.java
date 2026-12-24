package com.example.bibliotheque.service;

import com.example.bibliotheque.dto.NotificationEvent;
import com.example.bibliotheque.entity.Ouvrage;
import com.example.bibliotheque.entity.Reservation;
import com.example.bibliotheque.entity.StatutReservation;
import com.example.bibliotheque.producer.NotificationProducer;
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
    private final NotificationProducer notificationProducer;
    private final DestinataireResolver destinataireResolver;

    public Reservation creer(Reservation r) {
        Ouvrage o = ouvrageRepo.findById(r.getOuvrage().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ouvrage introuvable"));
        r.setId(null);
        r.setOuvrage(o);
        r.setDateReservation(LocalDateTime.now());
        r.setStatut(StatutReservation.EN_ATTENTE);
        Reservation saved = reservationRepo.save(r);
        
        String destinataire = destinataireResolver.resoudre(saved.getEtudiantId());
        if (destinataire != null) {
            notificationProducer.envoyer(new NotificationEvent(
                    destinataire,
                    "reservation.creee",
                    "Réservation enregistrée",
                    "Votre réservation de l'ouvrage « " + o.getTitre() + " » est en attente.",
                    "IN_APP"));
        }

        return saved;
    }
}