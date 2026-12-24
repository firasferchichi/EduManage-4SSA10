package com.example.bibliotheque.scheduler;

import com.example.bibliotheque.service.DestinataireResolver;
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
    private final DestinataireResolver destinataireResolver;   // ajouté

    public int envoyerRappels() {
        var retards = empruntService.retards();
        retards.forEach(e -> {
            String destinataire = destinataireResolver.resoudre(e.getEtudiantId());
            if (destinataire != null) {
                notificationProducer.envoyer(new NotificationEvent(
                        destinataire,
                        "emprunt.retard",
                        "Emprunt en retard",
                        "Votre emprunt du " + e.getDateEmprunt() + " devait être rendu le "
                                + e.getDateRetourPrevue() + ". Merci de le retourner.",
                        "IN_APP"));
            }
        });
        return retards.size();
    }
}
