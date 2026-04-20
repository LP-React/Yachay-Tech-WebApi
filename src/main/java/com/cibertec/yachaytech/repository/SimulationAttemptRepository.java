package com.cibertec.yachaytech.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.yachaytech.entity.SimulationAttempt;
import com.cibertec.yachaytech.enums.AttemptStatus;

public interface SimulationAttemptRepository extends JpaRepository<SimulationAttempt, Long> {

    List<SimulationAttempt> findByStudentId(Long studentId);

    List<SimulationAttempt> findBySimulationId(Long simulationId);

    List<SimulationAttempt> findByStudentIdAndStatus(Long studentId, AttemptStatus status);

    Optional<SimulationAttempt> findBySimulationIdAndStudentIdAndStatus(Long simulationId, Long studentId, AttemptStatus status);

    List<SimulationAttempt> findByStudentIdOrderByStartedAtDesc(Long studentId);

    List<SimulationAttempt> findBySimulationIdOrderByStartedAtDesc(Long simulationId);

    List<SimulationAttempt> findBySimulationCourseIdOrderByStartedAtDesc(Long courseId);
}