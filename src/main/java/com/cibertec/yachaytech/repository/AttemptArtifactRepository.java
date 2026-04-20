package com.cibertec.yachaytech.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.yachaytech.entity.AttemptArtifact;

public interface AttemptArtifactRepository extends JpaRepository<AttemptArtifact, Long> {
    List<AttemptArtifact> findByAttemptId(Long attemptId);
}