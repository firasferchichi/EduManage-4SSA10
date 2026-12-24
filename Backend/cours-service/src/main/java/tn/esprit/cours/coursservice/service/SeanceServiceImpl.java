package tn.esprit.cours.coursservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.cours.coursservice.dto.NotificationEvent;
import tn.esprit.cours.coursservice.entity.*;
import tn.esprit.cours.coursservice.exception.BadRequestException;
import tn.esprit.cours.coursservice.exception.ConflictException;
import tn.esprit.cours.coursservice.exception.ResourceNotFoundException;
import tn.esprit.cours.coursservice.producer.NotificationProducer;
import tn.esprit.cours.coursservice.repository.SeanceRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SeanceServiceImpl implements SeanceService {

    private final SeanceRepository seanceRepository;
    private final CoursService coursService;
    private final SalleService salleService;
    private final InscriptionCoursService inscriptionCoursService;
    private final NotificationProducer notificationProducer;
    private final DestinataireResolver destinataireResolver;

    @Override
    public Seance create(Seance seance) {
        verifierHoraires(seance);
        seance.setId(null);
        seance.setCours(chargerCours(seance));
        seance.setSalle(chargerSalle(seance));
        seance.setStatut(StatutSeance.PLANIFIEE);
        return seanceRepository.save(seance);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seance> getAll() {
        return seanceRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Seance getById(Long id) {
        return seanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Séance introuvable avec l'id " + id));
    }

    @Override
    public Seance update(Long id, Seance seance) {
        Seance existante = getById(id);
        verifierHoraires(seance);
        existante.setCours(chargerCours(seance));
        existante.setSalle(chargerSalle(seance));
        existante.setDate(seance.getDate());
        existante.setHeureDebut(seance.getHeureDebut());
        existante.setHeureFin(seance.getHeureFin());
        // Le statut n'est PAS modifié ici : il change uniquement via /confirmer et /annuler
        return seanceRepository.save(existante);
    }

    @Override
    public void delete(Long id) {
        seanceRepository.delete(getById(id));
    }

    @Override
    public Seance confirmer(Long id) {
        Seance seance = getById(id);
        if (seance.getStatut() != StatutSeance.PLANIFIEE) {
            throw new ConflictException("Seule une séance PLANIFIEE peut être confirmée (statut actuel : "
                    + seance.getStatut() + ")");
        }
        seance.setStatut(StatutSeance.CONFIRMEE);
        return seanceRepository.save(seance);
    }

    @Override
    public Seance annuler(Long id) {
        Seance seance = getById(id);
        if (seance.getStatut() == StatutSeance.TERMINEE) {
            throw new ConflictException("Impossible d'annuler une séance TERMINEE");
        }
        if (seance.getStatut() == StatutSeance.ANNULEE) {
            throw new ConflictException("La séance est déjà ANNULEE");
        }
        seance.setStatut(StatutSeance.ANNULEE);
        Seance saved = seanceRepository.save(seance);

        Long coursId = saved.getCours().getId();
        String intitule = saved.getCours().getIntitule();
        for (InscriptionCours inscription : inscriptionCoursService.getByCours(coursId)) {
            String destinataire = destinataireResolver.resoudre(inscription.getEtudiantId());
            if (destinataire == null) {
                continue;   // étudiant introuvable : on passe au suivant
            }
            notificationProducer.envoyer(new NotificationEvent(
                    destinataire,
                    "seance.annulee",
                    "Séance annulée : " + intitule,
                    "La séance du " + saved.getDate() + " (" + saved.getHeureDebut() + " - "
                            + saved.getHeureFin() + ") du cours " + intitule + " est annulée.",
                    "IN_APP"));
        }
        return saved;
    }

    // ---------- méthodes utilitaires privées ----------

    private void verifierHoraires(Seance seance) {
        if (!seance.getHeureFin().isAfter(seance.getHeureDebut())) {
            throw new BadRequestException("L'heure de fin doit être après l'heure de début");
        }
    }

    private Cours chargerCours(Seance seance) {
        Long coursId = seance.getCours().getId();
        if (coursId == null) {
            throw new BadRequestException("L'id du cours est obligatoire (ex : \"cours\": {\"id\": 1})");
        }
        return coursService.getById(coursId);
    }

    private Salle chargerSalle(Seance seance) {
        Long salleId = seance.getSalle().getId();
        if (salleId == null) {
            throw new BadRequestException("L'id de la salle est obligatoire (ex : \"salle\": {\"id\": 1})");
        }
        return salleService.getById(salleId);
    }
}
