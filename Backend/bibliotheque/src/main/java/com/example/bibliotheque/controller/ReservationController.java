package com.example.bibliotheque.controller;

import com.example.bibliotheque.entity.Reservation;
import com.example.bibliotheque.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService service;

    @PostMapping
    public ResponseEntity<Reservation> creer(@RequestBody Reservation r) {
        Reservation saved = service.creer(r);
        return ResponseEntity.created(URI.create("/api/reservations/" + saved.getId())).body(saved);
    }
}