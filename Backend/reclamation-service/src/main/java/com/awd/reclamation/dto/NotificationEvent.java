package com.awd.reclamation.dto;

public record NotificationEvent(
        String destinataireId,
        String type,
        String titre,
        String contenu,
        String canal
) {}
