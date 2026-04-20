package com.cibertec.yachaytech.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.SimulationPhaseRequest;
import com.cibertec.yachaytech.dto.SimulationPhaseResponse;
import com.cibertec.yachaytech.entity.Simulation;
import com.cibertec.yachaytech.entity.SimulationPhase;
import com.cibertec.yachaytech.repository.SimulationPhaseRepository;
import com.cibertec.yachaytech.repository.SimulationRepository;
import com.cibertec.yachaytech.service.SimulationPhaseService;

@Service
@Transactional
public class SimulationPhaseServiceImpl implements SimulationPhaseService {

    private final SimulationPhaseRepository simulationPhaseRepository;
    private final SimulationRepository simulationRepository;

    public SimulationPhaseServiceImpl(SimulationPhaseRepository simulationPhaseRepository,
                                      SimulationRepository simulationRepository) {
        this.simulationPhaseRepository = simulationPhaseRepository;
        this.simulationRepository = simulationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationPhaseResponse> findAll() {
        return simulationPhaseRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SimulationPhaseResponse findById(Long id) {
        return toResponse(getPhaseById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationPhaseResponse> findBySimulationId(Long simulationId) {
        validateSimulationExists(simulationId);

        return simulationPhaseRepository.findBySimulationIdOrderByPhaseNumberAsc(simulationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public SimulationPhaseResponse create(SimulationPhaseRequest request) {
        Simulation simulation = getSimulationById(request.simulationId());

        validateSimulationIsActive(simulation);

        String phaseCode = normalizeCode(request.phaseCode());

        simulationPhaseRepository.findBySimulationIdAndPhaseNumber(simulation.getId(), request.phaseNumber())
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Ya existe una fase con ese número para esta simulación");
                });

        simulationPhaseRepository.findBySimulationIdAndPhaseCode(simulation.getId(), phaseCode)
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Ya existe una fase con ese código para esta simulación");
                });

        SimulationPhase phase = new SimulationPhase();
        phase.setSimulation(simulation);
        phase.setPhaseNumber(request.phaseNumber());
        phase.setPhaseCode(phaseCode);
        phase.setTitle(clean(request.title()));
        phase.setDescription(cleanNullable(request.description()));
        phase.setIsActive(request.isActive() != null ? request.isActive() : true);

        return toResponse(simulationPhaseRepository.save(phase));
    }

    @Override
    public SimulationPhaseResponse update(Long id, SimulationPhaseRequest request) {
        SimulationPhase phase = getPhaseById(id);
        Simulation simulation = getSimulationById(request.simulationId());

        validateSimulationIsActive(simulation);

        String phaseCode = normalizeCode(request.phaseCode());

        simulationPhaseRepository.findBySimulationIdAndPhaseNumber(simulation.getId(), request.phaseNumber())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Ya existe una fase con ese número para esta simulación");
                    }
                });

        simulationPhaseRepository.findBySimulationIdAndPhaseCode(simulation.getId(), phaseCode)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Ya existe una fase con ese código para esta simulación");
                    }
                });

        phase.setSimulation(simulation);
        phase.setPhaseNumber(request.phaseNumber());
        phase.setPhaseCode(phaseCode);
        phase.setTitle(clean(request.title()));
        phase.setDescription(cleanNullable(request.description()));

        if (request.isActive() != null) {
            phase.setIsActive(request.isActive());
        }

        return toResponse(simulationPhaseRepository.save(phase));
    }

    @Override
    public void delete(Long id) {
        SimulationPhase phase = getPhaseById(id);
        phase.setIsActive(false);
        simulationPhaseRepository.save(phase);
    }

    private SimulationPhase getPhaseById(Long id) {
        return simulationPhaseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fase no encontrada"));
    }

    private Simulation getSimulationById(Long id) {
        return simulationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Simulación no encontrada"));
    }

    private void validateSimulationExists(Long simulationId) {
        if (!simulationRepository.existsById(simulationId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Simulación no encontrada");
        }
    }

    private void validateSimulationIsActive(Simulation simulation) {
        if (Boolean.FALSE.equals(simulation.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede usar una simulación inactiva");
        }
    }

    private SimulationPhaseResponse toResponse(SimulationPhase phase) {
        return new SimulationPhaseResponse(
                phase.getId(),
                phase.getSimulation().getId(),
                phase.getSimulation().getCode(),
                phase.getSimulation().getTitle(),
                phase.getPhaseNumber(),
                phase.getPhaseCode(),
                phase.getTitle(),
                phase.getDescription(),
                phase.getIsActive(),
                phase.getCreatedAt(),
                phase.getUpdatedAt()
        );
    }

    private String normalizeCode(String code) {
        return code == null ? null : code.trim().toUpperCase();
    }

    private String clean(String value) {
        return value == null ? null : value.trim();
    }

    private String cleanNullable(String value) {
        if (value == null) {
            return null;
        }

        String cleaned = value.trim();
        return cleaned.isEmpty() ? null : cleaned;
    }
}