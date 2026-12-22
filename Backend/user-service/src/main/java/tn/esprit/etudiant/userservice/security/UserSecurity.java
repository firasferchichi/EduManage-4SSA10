package tn.esprit.etudiant.userservice.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import tn.esprit.etudiant.userservice.repository.UserRepository;

@Component("userSecurity")
@RequiredArgsConstructor
public class UserSecurity {

    private final UserRepository userRepository;

    public boolean isOwner(Long userId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        String sub = authentication.getName();
        return userRepository.findById(userId)
                .map(u -> sub.equals(u.getKeycloakId()))
                .orElse(false);
    }
}