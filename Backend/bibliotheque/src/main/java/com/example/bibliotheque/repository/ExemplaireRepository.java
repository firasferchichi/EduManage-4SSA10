
package com.example.bibliotheque.repository;

import com.example.bibliotheque.entity.Exemplaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface ExemplaireRepository
        extends JpaRepository<Exemplaire, Long>
{}
