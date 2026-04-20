package com.cibertec.yachaytech.service;

import java.util.List;

import com.cibertec.yachaytech.dto.SimulationNodeRequest;
import com.cibertec.yachaytech.dto.SimulationNodeResponse;

public interface SimulationNodeService {

    List<SimulationNodeResponse> findAll();

    SimulationNodeResponse findById(Long id);

    List<SimulationNodeResponse> findBySimulationId(Long simulationId);

    SimulationNodeResponse create(SimulationNodeRequest request);

    SimulationNodeResponse update(Long id, SimulationNodeRequest request);

    void delete(Long id);
}