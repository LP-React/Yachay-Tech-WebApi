package com.cibertec.yachaytech.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.yachaytech.entity.SimulationPhase;

public interface SimulationPhaseRepository extends JpaRepository<SimulationPhase, Long> {

    List<SimulationPhase> findBySimulationIdOrderByPhaseNumberAsc(Long simulationId);

    List<SimulationPhase> findBySimulationIdAndIsActiveTrueOrderByPhaseNumberAsc(Long simulationId);

    Optional<SimulationPhase> findBySimulationIdAndPhaseNumber(Long simulationId, Integer phaseNumber);

    Optional<SimulationPhase> findBySimulationIdAndPhaseCode(Long simulationId, String phaseCode);
}