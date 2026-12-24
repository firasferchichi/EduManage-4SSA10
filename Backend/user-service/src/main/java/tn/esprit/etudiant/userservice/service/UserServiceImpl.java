package tn.esprit.etudiant.userservice.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.etudiant.userservice.dto.NotificationEvent;
import tn.esprit.etudiant.userservice.dto.RegisterRequest;
import tn.esprit.etudiant.userservice.dto.UpdateUserRequest;
import tn.esprit.etudiant.userservice.dto.UserResponse;
import tn.esprit.etudiant.userservice.entities.Role;
import tn.esprit.etudiant.userservice.entities.User;
import tn.esprit.etudiant.userservice.producer.NotificationProducer;
import tn.esprit.etudiant.userservice.repository.UserRepository;

@Service
@Transactional
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final KeycloakAdminService keycloak;
    private final NotificationProducer notificationProducer;

    @Override
    public UserResponse register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        String keycloakId = keycloak.createUser(username, email,
                request.firstName(), request.lastName(),
                request.password(), request.role().name());

        try {
            User user = User.builder()
                    .keycloakId(keycloakId)
                    .username(username)
                    .email(email)
                    .firstName(request.firstName())
                    .lastName(request.lastName())
                    .role(request.role())
                    .enabled(true)
                    .build();
            User saved = userRepository.save(user);

            notificationProducer.envoyer(new NotificationEvent(
                    keycloakId,
                    "etudiant.inscrit",
                    "Bienvenue sur EduManage",
                    "Bonjour " + request.firstName() + ", votre compte (" + request.role()
                            + ") a été créé. Identifiant : " + username + ".",
                    "IN_APP"));

            return mapToResponse(saved);
        } catch (RuntimeException e) {
            keycloak.deleteUser(keycloakId);
            throw e;
        }
    }

    /** Profil de l'utilisateur connecté (créé automatiquement s'il n'existe pas encore). */
    @Override
    public UserResponse getCurrentUser(Jwt jwt) {
        User user = userRepository.findByKeycloakId(jwt.getSubject())
                .orElseGet(() -> userRepository.save(User.builder()
                        .keycloakId(jwt.getSubject())
                        .username(jwt.getClaimAsString("preferred_username"))
                        .email(jwt.getClaimAsString("email"))
                        .firstName(jwt.getClaimAsString("given_name"))
                        .lastName(jwt.getClaimAsString("family_name"))
                        .role(extractRole(jwt))
                        .enabled(true)
                        .build()));
        return mapToResponse(user);
    }

    private Role extractRole(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> roles) {
            for (Role r : Role.values()) {
                if (roles.contains(r.name())) {
                    return r;
                }
            }
        }
        return Role.ETUDIANT;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return mapToResponse(findOrThrow(id));
    }

    @Override
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = findOrThrow(id);
        String email = request.email().trim().toLowerCase();

        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        keycloak.updateUser(user.getKeycloakId(), email,
                request.firstName(), request.lastName());

        user.setEmail(email);
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        return mapToResponse(userRepository.save(user));
    }

    @Override
    public void deleteUser(Long id) {
        User user = findOrThrow(id);
        keycloak.deleteUser(user.getKeycloakId());
        userRepository.delete(user);
    }

    @Override
    public UserResponse updateUserStatus(Long id, Boolean enabled) {
        User user = findOrThrow(id);
        keycloak.setEnabled(user.getKeycloakId(), enabled);
        user.setEnabled(enabled);
        return mapToResponse(userRepository.save(user));
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private UserResponse mapToResponse(User u) {
        return new UserResponse(u.getId(), u.getKeycloakId(), u.getUsername(),
                u.getEmail(), u.getFirstName(), u.getLastName(),
                u.getRole(), u.getEnabled(), u.getCreatedAt());
    }
}