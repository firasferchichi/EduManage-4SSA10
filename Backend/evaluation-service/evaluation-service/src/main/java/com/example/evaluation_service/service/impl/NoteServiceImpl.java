package com.example.evaluation_service.service.impl;

import com.example.evaluation_service.dto.NotificationEvent;
import com.example.evaluation_service.entity.Note;
import com.example.evaluation_service.entity.Evaluation;
import com.example.evaluation_service.producer.NotificationProducer;
import com.example.evaluation_service.repository.NoteRepository;
import com.example.evaluation_service.repository.EvaluationRepository;
import com.example.evaluation_service.service.DestinataireResolver;
import com.example.evaluation_service.service.NoteService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteRepository repository;
    private final EvaluationRepository evaluationRepository;
    private final NotificationProducer notificationProducer;
    private final DestinataireResolver  destinataireResolver;

    @Override
    public Note ajouter(Note note) {
        Long evaluationId = note.getEvaluation() != null
                ? note.getEvaluation().getId() : null;

        Evaluation evaluation = trouverEvaluation(evaluationId);
        note.setEvaluation(evaluation);

        Note saved = repository.save(note);

        String destinataire = destinataireResolver.resoudre(saved.getEtudiantId());
        if (destinataire != null) {
            notificationProducer.envoyer(new NotificationEvent(
                    destinataire,
                    "note.publiee",
                    "Nouvelle note disponible",
                    construireContenuNote(saved),
                    "IN_APP"));
        }

        return saved;
    }

    private String construireContenuNote(Note n) {
        String contenu = "Une nouvelle note a été saisie : " + n.getValeur() + ".";
        if (n.getAppreciation() != null && !n.getAppreciation().isBlank()) {
            contenu += " Appréciation : " + n.getAppreciation();
        }
        return contenu;
    }

    @Override
    public List<Note> afficherTout() {
        return repository.findAll();
    }

    @Override
    public Note afficherParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Note introuvable : " + id
                ));
    }

    @Override
    public Note modifier(Long id, Note nouvelle) {
        Note ancienne = afficherParId(id);

        ancienne.setEtudiantId(nouvelle.getEtudiantId());
        ancienne.setValeur(nouvelle.getValeur());
        ancienne.setAppreciation(nouvelle.getAppreciation());
        ancienne.setDateSaisie(nouvelle.getDateSaisie());

        if (nouvelle.getEvaluation() != null
                && nouvelle.getEvaluation().getId() != null) {
            ancienne.setEvaluation(
                    trouverEvaluation(nouvelle.getEvaluation().getId())
            );
        }

        return repository.save(ancienne);
    }

    private Evaluation trouverEvaluation(Long id) {
        if (id == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "L'identifiant de l'évaluation est obligatoire"
            );
        }

        return evaluationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Evaluation introuvable : " + id
                ));
    }

    @Override
    public void supprimer(Long id) {
        repository.delete(afficherParId(id));
    }

    @Override
    public List<Note> afficherParEtudiant(Long etudiantId) {
        return repository.findByEtudiantId(etudiantId);
    }
}