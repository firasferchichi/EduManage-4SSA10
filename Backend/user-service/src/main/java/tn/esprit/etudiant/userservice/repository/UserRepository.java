package tn.esprit.etudiant.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.etudiant.userservice.entities.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    Optional<User> findByKeycloakId(String keycloakId);
}
