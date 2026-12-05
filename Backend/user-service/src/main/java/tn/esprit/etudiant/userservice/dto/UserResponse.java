package tn.esprit.etudiant.userservice.dto;

import tn.esprit.etudiant.userservice.entities.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String email,
        Role role,
        Boolean enabled,
        LocalDateTime createdAt
) {}

