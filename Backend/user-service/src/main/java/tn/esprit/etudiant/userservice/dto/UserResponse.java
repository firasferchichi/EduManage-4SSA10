package tn.esprit.etudiant.userservice.dto;

import tn.esprit.etudiant.userservice.entities.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String keycloakId,
        String username,
        String email,
        String firstName,
        String lastName,
        Role role,
        Boolean enabled,
        LocalDateTime createdAt
) {}

