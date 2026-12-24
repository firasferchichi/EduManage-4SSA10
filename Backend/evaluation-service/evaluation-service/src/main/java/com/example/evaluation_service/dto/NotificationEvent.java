package com.example.evaluation_service.dto;

public record NotificationEvent(
        String destinataireId,
        String type,
        String titre,
        String contenu,
        String canal
) {}
