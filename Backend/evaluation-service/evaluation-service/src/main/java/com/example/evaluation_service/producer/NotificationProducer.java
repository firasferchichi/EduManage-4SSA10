package com.example.evaluation_service.producer;

import com.example.evaluation_service.config.RabbitMQConfig;
import com.example.evaluation_service.dto.NotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;


@Service
public class NotificationProducer {

    private static final Logger log = LoggerFactory.getLogger(NotificationProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public NotificationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyer(NotificationEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.NOTIFICATION_QUEUE, event);
            log.info("Notification envoyée à RabbitMQ : {}", event);
        } catch (Exception e) {
            // une panne RabbitMQ ne doit pas faire échouer la saisie de la note
            log.error("Échec de publication de la notification : {}", event, e);
        }
    }
}