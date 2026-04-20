package com.cibertec.yachaytech.service;

import java.util.List;

import com.cibertec.yachaytech.dto.SimulationPhaseRequest;
import com.cibertec.yachaytech.dto.SimulationPhaseResponse;

public interface SimulationPhaseService {

    List<SimulationPhaseResponse> findAll();

    SimulationPhaseResponse findById(Long id);

    List<SimulationPhaseResponse> findBySimulationId(Long simulationId);

    SimulationPhaseResponse create(SimulationPhaseRequest request);

    SimulationPhaseResponse update(Long id, SimulationPhaseRequest request);

    void delete(Long id);
}