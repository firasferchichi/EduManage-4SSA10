package tn.esprit.notificationservice.consumer;

import java.time.LocalDateTime;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import tn.esprit.notificationservice.config.RabbitMQConfig;
import tn.esprit.notificationservice.dto.NotificationEvent;
import tn.esprit.notificationservice.entity.Canal;
import tn.esprit.notificationservice.entity.Notification;
import tn.esprit.notificationservice.entity.StatutNotification;
import tn.esprit.notificationservice.repository.NotificationRepository;

@Service
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationRepository repository;

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void recevoir(NotificationEvent e) {
        System.out.println("=== NOUVELLE NOTIFICATION === " + e);
        Canal canal = e.canal() != null ? e.canal() : Canal.IN_APP;

        if (canal != Canal.IN_APP) {
            System.out.println("[SIMULATION " + canal + "] vers " + e.destinataireId() + " : " + e.contenu());
        }

        repository.save(Notification.builder()
                .destinataireId(e.destinataireId())
                .canal(canal)
                .type(e.type())
                .titre(e.titre())
                .contenu(e.contenu())
                .statut(StatutNotification.ENVOYEE)
                .tentatives(1)
                .evenementSource(e.type())
                .dateCreation(LocalDateTime.now())
                .dateEnvoi(LocalDateTime.now())
                .lue(false)
                .build());
    }
}