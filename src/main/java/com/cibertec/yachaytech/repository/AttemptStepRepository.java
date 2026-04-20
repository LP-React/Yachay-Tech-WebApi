package com.cibertec.yachaytech.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.yachaytech.entity.AttemptStep;

public interface AttemptStepRepository extends JpaRepository<AttemptStep, Long> {

    List<AttemptStep> findByAttemptIdOrderByStepNumberAsc(Long attemptId);

    Optional<AttemptStep> findTopByAttemptIdOrderByStepNumberDesc(Long attemptId);
}