package tn.unicore.edumanage.frais.service;

import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.unicore.edumanage.frais.client.UserClient;

@Service
public class DestinataireResolver {

    private static final Logger log = LoggerFactory.getLogger(DestinataireResolver.class);
    private final UserClient userClient;

    public DestinataireResolver(UserClient userClient) {
        this.userClient = userClient;
    }

    /** Renvoie le sub Keycloak, ou null si indisponible (404, 503...). */
    public String resoudre(Long etudiantId) {
        try {
            return userClient.getKeycloakId(etudiantId).keycloakId();
        } catch (FeignException.NotFound e) {
            log.warn("Étudiant {} introuvable dans user-service", etudiantId);
        } catch (FeignException e) {
            log.error("Erreur d'appel à user-service ({}) pour l'étudiant {}", e.status(), etudiantId);
        } catch (Exception e) {
            log.error("user-service indisponible pour l'étudiant {} : {}", etudiantId, e.getMessage());
        }
        return null;
    }
}