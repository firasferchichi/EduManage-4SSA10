package com.example.evaluation_service.service;

import com.example.evaluation_service.entity.Note;
import java.util.List;

public interface NoteService {

    Note ajouter(Note note);

    List<Note> afficherTout();

    Note afficherParId(Long id);

    Note modifier(Long id, Note note);

    void supprimer(Long id);

    List<Note> afficherParEtudiant(Long etudiantId);
}