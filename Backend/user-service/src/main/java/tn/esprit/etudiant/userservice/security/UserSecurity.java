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

        String email = authentication.getName();

        return userRepository.findById(userId)
                .map(user -> {
                    System.out.println("Database email: " + user.getEmail());
                    return user.getEmail().equals(email);
                })
                .orElse(false);
    }
}
