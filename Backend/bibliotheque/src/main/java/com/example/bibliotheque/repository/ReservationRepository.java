
package com.example.bibliotheque.repository;

import com.example.bibliotheque.entity.Reservation;
import com.example.bibliotheque.entity.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {}
