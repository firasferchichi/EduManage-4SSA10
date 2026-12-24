
package tn.unicore.edumanage.frais.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import tn.unicore.edumanage.frais.config.NotificationEvent;
import tn.unicore.edumanage.frais.config.RabbitMQConfig;

@Service
public class NotificationProducer {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public NotificationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyer(NotificationEvent event) {

        if (TransactionSynchronizationManager.isSynchronizationActive()) {

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {

                        @Override
                        public void afterCommit() {
                            publier(event);
                        }
                    }
            );

        } else {
            publier(event);
        }
    }

    private void publier(NotificationEvent event) {

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.NOTIFICATION_QUEUE,
                    event
            );

            log.info("Notification envoyée à RabbitMQ : {}", event);

        } catch (Exception e) {

            // RabbitMQ en panne ne doit pas faire échouer
            // le paiement déjà enregistré.

            log.error(
                    "Échec de publication de la notification : {}",
                    event,
                    e
            );
        }
    }
}
