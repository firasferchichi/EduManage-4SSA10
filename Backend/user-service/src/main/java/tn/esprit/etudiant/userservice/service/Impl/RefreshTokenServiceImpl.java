package tn.esprit.etudiant.userservice.service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.etudiant.userservice.dto.AuthResponse;
import tn.esprit.etudiant.userservice.entities.RefreshToken;
import tn.esprit.etudiant.userservice.entities.Session;
import tn.esprit.etudiant.userservice.entities.User;
import tn.esprit.etudiant.userservice.repository.RefreshTokenRepository;
import tn.esprit.etudiant.userservice.repository.SessionRepository;
import tn.esprit.etudiant.userservice.service.JwtService;
import tn.esprit.etudiant.userservice.service.RefreshTokenService;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final SessionRepository sessionRepository;
    @Value("${jwt.refresh-expiration:604800000}")
    private long refreshExpiration;

    @Value("${jwt.expiration:86400000}")
    private long accessExpiration;

    @Override
    @Transactional
    public RefreshToken createRefreshToken(User user, Session session) {

        byte[] randomBytes = new byte[64];
        new SecureRandom().nextBytes(randomBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(token)
                .session(session)
                .expirationTime(
                        LocalDateTime.now().plusNanos(refreshExpiration * 1_000_000)
                )
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    @Transactional
    public AuthResponse refreshAccessToken(String token) {

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenAndRevokedFalse(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid refresh token"));

        if (refreshToken.getExpirationTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Refresh token has expired");
        }

        Session session = refreshToken.getSession();

        if (Boolean.TRUE.equals(session.getRevoked())
                || session.getExpirationTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Session is expired or revoked");
        }

        User user = session.getUser();

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new IllegalArgumentException("User account is disabled");
        }

        String newAccessToken = jwtService.generateToken(
                user,
                session.getId()
        );

        return new AuthResponse(
                newAccessToken,
                refreshToken.getToken(),
                "Bearer",
                accessExpiration,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );
    }

    @Override
    @Transactional
    public void revokeRefreshToken(String token) {

        // Rechercher le refresh token actif
        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenAndRevokedFalse(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid refresh token"));

        // Récupérer l'identifiant de la session associée
        Long sessionId = refreshToken.getSession().getId();

        // Révoquer le refresh token
        refreshTokenRepository.revokeByToken(token);

        // Révoquer la session associée
        sessionRepository.revokeById(sessionId);
    }
}
