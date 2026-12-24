package tn.esprit.notificationservice.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.notificationservice.entity.Notification;
import tn.esprit.notificationservice.entity.StatutNotification;
import tn.esprit.notificationservice.repository.NotificationRepository;
import tn.esprit.notificationservice.security.Roles;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@SecurityRequirement(name = "keycloak")
public class NotificationController {

    private final NotificationRepository repository;

    @GetMapping("/me")
    @PreAuthorize(Roles.TOUS)
    public List<Notification> mesNotifications(@AuthenticationPrincipal Jwt jwt) {
        return repository.findByDestinataireIdOrderByDateCreationDesc(jwt.getSubject());
    }

    @PatchMapping("/{id}/lue")
    @PreAuthorize(Roles.TOUS)
    public Notification marquerLue(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        Notification n = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!jwt.getSubject().equals(n.getDestinataireId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        n.setLue(true);
        return repository.save(n);
    }

    @GetMapping
    @PreAuthorize(Roles.ADMIN)
    public List<Notification> parStatut(@RequestParam StatutNotification statut) {
        return repository.findByStatut(statut);
    }

    @PostMapping("/{id}/renvoyer")
    @PreAuthorize(Roles.ADMIN)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Notification renvoyer(@PathVariable String id) {
        Notification n = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        n.setStatut(StatutNotification.EN_ATTENTE);
        n.setTentatives((n.getTentatives() == null ? 0 : n.getTentatives()) + 1);
        return repository.save(n);   // le retry planifié viendra plus tard
    }
}
