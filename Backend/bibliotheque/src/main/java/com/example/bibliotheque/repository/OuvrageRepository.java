package com.example.bibliotheque.repository;

import com.example.bibliotheque.entity.Ouvrage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OuvrageRepository extends JpaRepository<Ouvrage, Long> {
    List<Ouvrage> findByTitreContainingIgnoreCase(String titre);
}