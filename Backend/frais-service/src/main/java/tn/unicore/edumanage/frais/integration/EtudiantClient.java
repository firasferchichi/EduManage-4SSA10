package tn.unicore.edumanage.frais.integration;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "etudiant-service")
public interface EtudiantClient {
    @GetMapping("/api/etudiants/{id}/parcours")
    EtudiantParcours parcours(@PathVariable("id") Long etudiantId);
}
