package com.example.bibliotheque.dto;

public record NotificationEvent(
        String destinataireId,
        String type,
        String titre,
        String contenu,
        String canal
) {}
