package com.example.evaluation_service.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.example.evaluation_service.entity.Evaluation;

public interface EvaluationRepository
        extends JpaRepository<Evaluation, Long> {
}