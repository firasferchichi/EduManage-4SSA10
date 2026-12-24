package tn.esprit.cours.coursservice.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import tn.esprit.cours.coursservice.config.RabbitMQConfig;
import tn.esprit.cours.coursservice.dto.NotificationEvent;

@Service
public class NotificationProducer {

    private static final Logger log = LoggerFactory.getLogger(NotificationProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public NotificationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /** Publie après le commit : pas de notification si l'annulation échoue. */
    public void envoyer(NotificationEvent event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publier(event);
                }
            });
        } else {
            publier(event);
        }
    }

    private void publier(NotificationEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.NOTIFICATION_QUEUE, event);
            log.info("Notification envoyée à RabbitMQ : {}", event);
        } catch (Exception e) {
            log.error("Échec de publication de la notification : {}", event, e);
        }
    }
}
