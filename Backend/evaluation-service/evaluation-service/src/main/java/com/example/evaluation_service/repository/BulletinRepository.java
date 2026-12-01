package com.example.evaluation_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.evaluation_service.entity.Bulletin;
import java.util.List;

public interface BulletinRepository
        extends JpaRepository<Bulletin, Long> {

    List<Bulletin> findByEtudiantId(Long etudiantId);
}