package com.cibertec.yachaytech.service;

import java.util.List;

import com.cibertec.yachaytech.dto.SimulationRequest;
import com.cibertec.yachaytech.dto.SimulationResponse;

public interface SimulationService {

    List<SimulationResponse> findAll();

    SimulationResponse findById(Long id);

    List<SimulationResponse> findByCourseId(Long courseId);

    SimulationResponse create(SimulationRequest request);

    SimulationResponse update(Long id, SimulationRequest request);

    void delete(Long id);
}