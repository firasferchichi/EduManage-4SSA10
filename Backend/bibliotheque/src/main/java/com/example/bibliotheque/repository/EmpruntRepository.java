
package com.example.bibliotheque.repository;

import com.example.bibliotheque.entity.Emprunt;
import com.example.bibliotheque.entity.StatutEmprunt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface EmpruntRepository
        extends JpaRepository<Emprunt, Long> {

    List<Emprunt> findByStatutAndDateRetourPrevueBefore(
            StatutEmprunt s, LocalDate d);
}
