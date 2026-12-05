package tn.esprit.etudiant.userservice.service;

import tn.esprit.etudiant.userservice.dto.AuthResponse;
import tn.esprit.etudiant.userservice.entities.RefreshToken;
import tn.esprit.etudiant.userservice.entities.Session;
import tn.esprit.etudiant.userservice.entities.User;

public interface RefreshTokenService {

    RefreshToken createRefreshToken(User user, Session session);

    AuthResponse refreshAccessToken(String token);

    void revokeRefreshToken(String token);
}
