package com.cibertec.yachaytech.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.SimulationNodeRequest;
import com.cibertec.yachaytech.dto.SimulationNodeResponse;
import com.cibertec.yachaytech.entity.Simulation;
import com.cibertec.yachaytech.entity.SimulationNode;
import com.cibertec.yachaytech.entity.SimulationPhase;
import com.cibertec.yachaytech.repository.SimulationNodeRepository;
import com.cibertec.yachaytech.repository.SimulationPhaseRepository;
import com.cibertec.yachaytech.repository.SimulationRepository;
import com.cibertec.yachaytech.service.SimulationNodeService;

@Service
@Transactional
public class SimulationNodeServiceImpl implements SimulationNodeService {

    private final SimulationNodeRepository simulationNodeRepository;
    private final SimulationRepository simulationRepository;
    private final SimulationPhaseRepository simulationPhaseRepository;

    public SimulationNodeServiceImpl(SimulationNodeRepository simulationNodeRepository,
                                     SimulationRepository simulationRepository,
                                     SimulationPhaseRepository simulationPhaseRepository) {
        this.simulationNodeRepository = simulationNodeRepository;
        this.simulationRepository = simulationRepository;
        this.simulationPhaseRepository = simulationPhaseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationNodeResponse> findAll() {
        return simulationNodeRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SimulationNodeResponse findById(Long id) {
        return toResponse(getNodeById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationNodeResponse> findBySimulationId(Long simulationId) {
        validateSimulationExists(simulationId);

        return simulationNodeRepository.findBySimulationIdOrderByDisplayOrderAsc(simulationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public SimulationNodeResponse create(SimulationNodeRequest request) {
        Simulation simulation = getSimulationById(request.simulationId());
        validateSimulationIsActive(simulation);

        SimulationPhase phase = resolvePhase(request.phaseId(), simulation.getId());
        String nodeCode = normalizeCode(request.nodeCode());

        simulationNodeRepository.findBySimulationIdAndNodeCode(simulation.getId(), nodeCode)
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Ya existe un nodo con ese código para esta simulación");
                });

        boolean isInitialNode = request.isInitialNode() != null ? request.isInitialNode() : false;

        validateInitialNodeRule(simulation.getId(), isInitialNode, null);

        SimulationNode node = new SimulationNode();
        node.setSimulation(simulation);
        node.setPhase(phase);
        node.setNodeCode(nodeCode);
        node.setTitle(clean(request.title()));
        node.setNodeType(request.nodeType());
        node.setPromptText(cleanNullable(request.promptText()));
        node.setContentText(cleanNullable(request.contentText()));
        node.setDisplayOrder(request.displayOrder());
        node.setIsInitialNode(isInitialNode);
        node.setIsFinalNode(request.isFinalNode() != null ? request.isFinalNode() : false);
        node.setShuffleOptions(request.shuffleOptions() != null ? request.shuffleOptions() : false);
        node.setIsActive(request.isActive() != null ? request.isActive() : true);

        return toResponse(simulationNodeRepository.save(node));
    }

    @Override
    public SimulationNodeResponse update(Long id, SimulationNodeRequest request) {
        SimulationNode node = getNodeById(id);
        Simulation simulation = getSimulationById(request.simulationId());
        validateSimulationIsActive(simulation);

        SimulationPhase phase = resolvePhase(request.phaseId(), simulation.getId());
        String nodeCode = normalizeCode(request.nodeCode());

        simulationNodeRepository.findBySimulationIdAndNodeCode(simulation.getId(), nodeCode)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Ya existe un nodo con ese código para esta simulación");
                    }
                });

        boolean isInitialNode = request.isInitialNode() != null ? request.isInitialNode() : false;

        validateInitialNodeRule(simulation.getId(), isInitialNode, id);

        node.setSimulation(simulation);
        node.setPhase(phase);
        node.setNodeCode(nodeCode);
        node.setTitle(clean(request.title()));
        node.setNodeType(request.nodeType());
        node.setPromptText(cleanNullable(request.promptText()));
        node.setContentText(cleanNullable(request.contentText()));
        node.setDisplayOrder(request.displayOrder());
        node.setIsInitialNode(isInitialNode);
        node.setIsFinalNode(request.isFinalNode() != null ? request.isFinalNode() : false);
        node.setShuffleOptions(request.shuffleOptions() != null ? request.shuffleOptions() : false);

        if (request.isActive() != null) {
            node.setIsActive(request.isActive());
        }

        return toResponse(simulationNodeRepository.save(node));
    }

    @Override
    public void delete(Long id) {
        SimulationNode node = getNodeById(id);
        node.setIsActive(false);
        simulationNodeRepository.save(node);
    }

    private SimulationNode getNodeById(Long id) {
        return simulationNodeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nodo no encontrado"));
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

    private SimulationPhase resolvePhase(Long phaseId, Long simulationId) {
        if (phaseId == null) {
            return null;
        }

        SimulationPhase phase = simulationPhaseRepository.findById(phaseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fase no encontrada"));

        if (!phase.getSimulation().getId().equals(simulationId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fase no pertenece a la simulación indicada");
        }

        if (Boolean.FALSE.equals(phase.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede usar una fase inactiva");
        }

        return phase;
    }

    private void validateInitialNodeRule(Long simulationId, boolean isInitialNode, Long currentNodeId) {
        if (!isInitialNode) {
            return;
        }

        simulationNodeRepository.findBySimulationIdAndIsInitialNodeTrue(simulationId)
                .ifPresent(existing -> {
                    if (currentNodeId == null || !existing.getId().equals(currentNodeId)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Ya existe un nodo inicial para esta simulación");
                    }
                });
    }

    private SimulationNodeResponse toResponse(SimulationNode node) {
        Long phaseId = null;
        String phaseCode = null;
        String phaseTitle = null;

        if (node.getPhase() != null) {
            phaseId = node.getPhase().getId();
            phaseCode = node.getPhase().getPhaseCode();
            phaseTitle = node.getPhase().getTitle();
        }

        return new SimulationNodeResponse(
                node.getId(),
                node.getSimulation().getId(),
                node.getSimulation().getCode(),
                node.getSimulation().getTitle(),
                phaseId,
                phaseCode,
                phaseTitle,
                node.getNodeCode(),
                node.getTitle(),
                node.getNodeType(),
                node.getPromptText(),
                node.getContentText(),
                node.getDisplayOrder(),
                node.getIsInitialNode(),
                node.getIsFinalNode(),
                node.getShuffleOptions(),
                node.getIsActive(),
                node.getCreatedAt(),
                node.getUpdatedAt()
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