package com.example.evaluation_service.service.impl;

import com.example.evaluation_service.dto.NotificationEvent;
import com.example.evaluation_service.entity.Bulletin;
import com.example.evaluation_service.producer.NotificationProducer;
import com.example.evaluation_service.repository.BulletinRepository;
import com.example.evaluation_service.service.BulletinService;

import com.example.evaluation_service.service.DestinataireResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BulletinServiceImpl implements BulletinService {

    private final BulletinRepository repository;
    private final NotificationProducer notificationProducer;
    private final DestinataireResolver destinataireResolver;

    @Override
    public Bulletin ajouter(Bulletin bulletin) {

        Bulletin saved = repository.save(bulletin);

        String destinataire = destinataireResolver.resoudre(saved.getEtudiantId());
        if (destinataire != null) {
            notificationProducer.envoyer(new NotificationEvent(
                    destinataire,
                    "bulletin.genere",
                    "Bulletin disponible",
                    "Votre bulletin du " + saved.getSemestre() + " (" + saved.getAnneeUniversitaire()
                            + ") est disponible. Moyenne : " + saved.getMoyenneGenerale()
                            + ", mention : " + saved.getMention() + ".",
                    "IN_APP"));
        }

        return saved;
    }

    @Override
    public List<Bulletin> afficherTout() {
        return repository.findAll();
    }

    @Override
    public Bulletin afficherParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Bulletin introuvable : " + id
                ));
    }

    @Override
    public Bulletin modifier(Long id, Bulletin nouveau) {
        Bulletin ancien = afficherParId(id);

        ancien.setEtudiantId(nouveau.getEtudiantId());
        ancien.setSemestre(nouveau.getSemestre());
        ancien.setAnneeUniversitaire(nouveau.getAnneeUniversitaire());
        ancien.setMoyenneGenerale(nouveau.getMoyenneGenerale());
        ancien.setMention(nouveau.getMention());
        ancien.setDateGeneration(nouveau.getDateGeneration());

        return repository.save(ancien);
    }

    @Override
    public void supprimer(Long id) {
        repository.delete(afficherParId(id));
    }

    @Override
    public List<Bulletin> afficherParEtudiant(Long etudiantId) {
        return repository.findByEtudiantId(etudiantId);
    }
}