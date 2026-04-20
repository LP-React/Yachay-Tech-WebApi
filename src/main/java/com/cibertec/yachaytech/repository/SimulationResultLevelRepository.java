package com.cibertec.yachaytech.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.yachaytech.entity.SimulationResultLevel;

public interface SimulationResultLevelRepository extends JpaRepository<SimulationResultLevel, Long> {

    List<SimulationResultLevel> findBySimulationIdOrderByDisplayOrderAsc(Long simulationId);

    List<SimulationResultLevel> findBySimulationIdAndIsActiveTrueOrderByDisplayOrderAsc(Long simulationId);

    Optional<SimulationResultLevel> findBySimulationIdAndLevelCode(Long simulationId, String levelCode);
}