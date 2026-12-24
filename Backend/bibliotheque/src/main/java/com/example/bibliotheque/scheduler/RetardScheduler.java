package com.example.bibliotheque.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.bibliotheque.dto.NotificationEvent;
import com.example.bibliotheque.producer.NotificationProducer;
import com.example.bibliotheque.service.EmpruntService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RetardScheduler {

    private final EmpruntService empruntService;
    private final NotificationProducer notificationProducer;

    // Tous les jours à 08:00
    @Scheduled(cron = "0 0 8 * * *")
    public void notifierRetards() {
        envoyerRappels();
    }

    public int envoyerRappels() {
        var retards = empruntService.retards();
        retards.forEach(e -> notificationProducer.envoyer(new NotificationEvent(
                String.valueOf(e.getEtudiantId()),
                "emprunt.retard",
                "Emprunt en retard",
                "Votre emprunt du " + e.getDateEmprunt() + " devait être rendu le "
                        + e.getDateRetourPrevue() + ". Merci de le retourner.",
                "IN_APP")));
        return retards.size();
    }
}
