package tn.unicore.edumanage.frais.config;

public record NotificationEvent(
        String destinataireId,
        String type,
        String titre,
        String contenu,
        String canal
) {}
