package tn.esprit.notificationservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.notificationservice.entity.Notification;
import tn.esprit.notificationservice.entity.StatutNotification;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {
    List<Notification> findByDestinataireIdOrderByDateCreationDesc(String destinataireId);
    List<Notification> findByStatut(StatutNotification statut);
}
