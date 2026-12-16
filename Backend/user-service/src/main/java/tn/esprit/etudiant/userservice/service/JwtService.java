package tn.esprit.etudiant.userservice.service;

import io.jsonwebtoken.Claims;
import tn.esprit.etudiant.userservice.entities.User;

public interface JwtService {

    String generateToken(User user, Long sessionId);

    Claims extractClaims(String token);

    boolean isTokenValid(String token);
}