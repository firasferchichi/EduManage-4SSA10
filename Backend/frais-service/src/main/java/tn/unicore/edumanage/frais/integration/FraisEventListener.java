package tn.unicore.edumanage.frais.integration;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.unicore.edumanage.frais.domain.Facture;
import tn.unicore.edumanage.frais.domain.StatutFacture;
import tn.unicore.edumanage.frais.repository.FactureRepository;
import tn.unicore.edumanage.frais.service.FactureService;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class FraisEventListener {
    private final FactureRepository factureRepository;
    private final FactureService factureService;

    public FraisEventListener(FactureRepository factureRepository, FactureService factureService) {
        this.factureRepository = factureRepository;
        this.factureService = factureService;
    }

    @RabbitListener(queues = "frais.etudiant.inscrit")
    public void onEtudiantInscrit(Map<String, Object> event) {
        Object id = event.get("etudiantId");
        if (id != null) {
            factureService.recalculerBrouillon(Long.valueOf(id.toString()));
        }
    }

    @RabbitListener(queues = "frais.emprunt.retard")
    public void onEmpruntRetard(Map<String, Object> event) {
        Object studentId = event.get("etudiantId");
        if (studentId == null) {
            return;
        }
        Long etudiantId = Long.valueOf(studentId.toString());
        BigDecimal penalite = event.get("penalite") == null
                ? BigDecimal.ZERO
                : new BigDecimal(event.get("penalite").toString());
        for (Facture facture : factureRepository.findAllByEtudiantIdOrderByIdAsc(etudiantId)) {
            if (facture.getStatut() != StatutFacture.ANNULEE) {
                facture.ajouterPenalite(penalite);
            }
        }
        factureRepository.saveAll(factureRepository.findAllByEtudiantIdOrderByIdAsc(etudiantId));
    }
}
