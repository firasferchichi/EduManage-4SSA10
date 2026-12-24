package com.awd.reclamation.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import feign.FeignException;

@Service
public class DestinataireResolver {

    private static final Logger log = LoggerFactory.getLogger(DestinataireResolver.class);
    private final UserClient userClient;

    public DestinataireResolver(UserClient userClient) {
        this.userClient = userClient;
    }

    public String resoudre(Long userId) {
        try {
            return userClient.getKeycloakId(userId).keycloakId();
        } catch (FeignException.NotFound e) {
            log.warn("Utilisateur {} introuvable dans user-service", userId);
        } catch (FeignException e) {
            log.error("Erreur d'appel à user-service ({}) pour l'utilisateur {}", e.status(), userId);
        } catch (Exception e) {
            log.error("user-service indisponible pour l'utilisateur {} : {}", userId, e.getMessage());
        }
        return null;
    }
}
