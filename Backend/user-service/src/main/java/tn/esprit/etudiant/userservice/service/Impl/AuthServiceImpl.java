package tn.esprit.etudiant.userservice.service.Impl;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tn.esprit.etudiant.userservice.dto.AuthResponse;
import tn.esprit.etudiant.userservice.dto.LoginRequest;
import tn.esprit.etudiant.userservice.dto.RegisterRequest;
import tn.esprit.etudiant.userservice.dto.UserResponse;
import tn.esprit.etudiant.userservice.entities.RefreshToken;
import tn.esprit.etudiant.userservice.entities.Role;
import tn.esprit.etudiant.userservice.entities.Session;
import tn.esprit.etudiant.userservice.entities.User;
import tn.esprit.etudiant.userservice.repository.SessionRepository;
import tn.esprit.etudiant.userservice.repository.UserRepository;
import tn.esprit.etudiant.userservice.service.AuthService;
import tn.esprit.etudiant.userservice.service.JwtService;
import tn.esprit.etudiant.userservice.service.RefreshTokenService;

import java.time.LocalDateTime;

@AllArgsConstructor
@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public final JwtService jwtService;
    private final SessionRepository sessionRepository;
    private final RefreshTokenService refreshTokenService;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        String username = request.username().trim();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.ETUDIANT)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getEnabled(),
                savedUser.getCreatedAt()
        );
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid email or password"));

        if (!user.getEnabled()) {
            throw new DisabledException("Account is disabled");
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        LocalDateTime now = LocalDateTime.now();

        Session session = Session.builder()
                .user(user)
                .startTime(now)
                .expirationTime(now.plusDays(7))
                .lastActivity(now)
                .revoked(false)
                .build();

        Session savedSession = sessionRepository.save(session);
        String accessToken = jwtService.generateToken(user, savedSession.getId());

        RefreshToken refreshToken =
                refreshTokenService.createRefreshToken(user, savedSession);

        return new AuthResponse(
                accessToken,
                refreshToken.getToken(),
                "Bearer",
                86400000L,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );
    }

}
