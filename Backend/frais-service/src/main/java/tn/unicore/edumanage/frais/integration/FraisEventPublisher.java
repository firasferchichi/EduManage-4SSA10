package tn.unicore.edumanage.frais.integration;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class FraisEventPublisher {
    private final RabbitTemplate rabbitTemplate;

    public FraisEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void paiementRecu(Object event) {
        try {
            rabbitTemplate.convertAndSend("edumanage.events", "paiement.recu", event);
        } catch (RuntimeException ignored) {
        }
    }

    public void echeanceProche(Object event) {
        try {
            rabbitTemplate.convertAndSend("edumanage.events", "echeance.proche", event);
        } catch (RuntimeException ignored) {
        }
    }

    public void inscriptionConfirme(Long etudiantId) {
        try {
            rabbitTemplate.convertAndSend("edumanage.events", "etudiant.inscription.confirme",
                    new EtudiantEvent(etudiantId));
        } catch (RuntimeException ignored) {
        }
    }

    public record EtudiantEvent(Long etudiantId) {
    }
}
