package com.cibertec.yachaytech.service;

import java.util.List;

import com.cibertec.yachaytech.dto.SimulationResultLevelRequest;
import com.cibertec.yachaytech.dto.SimulationResultLevelResponse;

public interface SimulationResultLevelService {

    List<SimulationResultLevelResponse> findAll();

    SimulationResultLevelResponse findById(Long id);

    List<SimulationResultLevelResponse> findBySimulationId(Long simulationId);

    SimulationResultLevelResponse create(SimulationResultLevelRequest request);

    SimulationResultLevelResponse update(Long id, SimulationResultLevelRequest request);

    void delete(Long id);
}