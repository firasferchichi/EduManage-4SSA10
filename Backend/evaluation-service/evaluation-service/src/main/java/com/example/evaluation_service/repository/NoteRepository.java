package com.example.evaluation_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.evaluation_service.entity.Note;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByEtudiantId(Long etudiantId);

    List<Note> findByEvaluationId(Long evaluationId);
}