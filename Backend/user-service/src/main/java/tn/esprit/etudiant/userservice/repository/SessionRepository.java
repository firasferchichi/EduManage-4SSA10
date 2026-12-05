package tn.esprit.etudiant.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.etudiant.userservice.entities.Session;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {

    @Modifying
    @Query("UPDATE Session s SET s.revoked = true WHERE s.id = :sessionId")
    int revokeById(@Param("sessionId") Long sessionId);

    @Query("SELECT s FROM Session s JOIN FETCH s.user WHERE s.id = :id")
    Optional<Session> findByIdWithUser(@Param("id") Long id);
}
