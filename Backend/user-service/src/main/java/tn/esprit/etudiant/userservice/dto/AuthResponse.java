package tn.esprit.etudiant.userservice.dto;

import tn.esprit.etudiant.userservice.entities.Role;

public record AuthResponse(

        String accessToken,

        String refreshToken,

        String tokenType,

        Long expiresIn,

        Long userId,

        String username,

        String email,

        Role role

) {}
