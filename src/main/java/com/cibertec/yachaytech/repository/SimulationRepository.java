package com.cibertec.yachaytech.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.yachaytech.entity.Simulation;

public interface SimulationRepository extends JpaRepository<Simulation, Long> {

    Optional<Simulation> findByCode(String code);

    boolean existsByCode(String code);

    List<Simulation> findByCourseId(Long courseId);

    List<Simulation> findByCourseIdAndIsActiveTrue(Long courseId);
}