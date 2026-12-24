package tn.esprit.notificationservice.dto;

import tn.esprit.notificationservice.entity.Canal;

public record NotificationEvent(
        String destinataireId,
        String type,
        String titre,
        String contenu,
        Canal canal
) {
}
