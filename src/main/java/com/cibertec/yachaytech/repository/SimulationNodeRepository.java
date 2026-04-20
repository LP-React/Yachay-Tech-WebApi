package com.cibertec.yachaytech.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.yachaytech.entity.SimulationNode;

public interface SimulationNodeRepository extends JpaRepository<SimulationNode, Long> {

    List<SimulationNode> findBySimulationIdOrderByDisplayOrderAsc(Long simulationId);

    List<SimulationNode> findBySimulationIdAndIsActiveTrueOrderByDisplayOrderAsc(Long simulationId);

    Optional<SimulationNode> findBySimulationIdAndIsInitialNodeTrue(Long simulationId);

    Optional<SimulationNode> findBySimulationIdAndIsInitialNodeTrueAndIsActiveTrue(Long simulationId);

    Optional<SimulationNode> findBySimulationIdAndNodeCode(Long simulationId, String nodeCode);

    Optional<SimulationNode> findFirstBySimulationIdAndDisplayOrderGreaterThanAndIsActiveTrueOrderByDisplayOrderAsc(
            Long simulationId, Integer displayOrder);
}