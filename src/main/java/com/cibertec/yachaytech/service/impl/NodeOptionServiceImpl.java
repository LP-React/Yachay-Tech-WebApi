package com.cibertec.yachaytech.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.NodeOptionRequest;
import com.cibertec.yachaytech.dto.NodeOptionResponse;
import com.cibertec.yachaytech.entity.NodeOption;
import com.cibertec.yachaytech.entity.SimulationNode;
import com.cibertec.yachaytech.enums.NodeType;
import com.cibertec.yachaytech.repository.NodeOptionRepository;
import com.cibertec.yachaytech.repository.SimulationNodeRepository;
import com.cibertec.yachaytech.service.NodeOptionService;

@Service
@Transactional
public class NodeOptionServiceImpl implements NodeOptionService {

    private final NodeOptionRepository nodeOptionRepository;
    private final SimulationNodeRepository simulationNodeRepository;

    public NodeOptionServiceImpl(NodeOptionRepository nodeOptionRepository,
                                 SimulationNodeRepository simulationNodeRepository) {
        this.nodeOptionRepository = nodeOptionRepository;
        this.simulationNodeRepository = simulationNodeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NodeOptionResponse> findAll() {
        return nodeOptionRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NodeOptionResponse findById(Long id) {
        return toResponse(getOptionById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NodeOptionResponse> findByNodeId(Long nodeId) {
        validateNodeExists(nodeId);

        return nodeOptionRepository.findByNodeIdOrderByDisplayOrderAsc(nodeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public NodeOptionResponse create(NodeOptionRequest request) {
        SimulationNode node = getNodeById(request.nodeId());
        validateBaseNode(node);

        String optionCode = normalizeCode(request.optionCode());

        nodeOptionRepository.findByNodeIdAndOptionCode(node.getId(), optionCode)
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Ya existe una opción con ese código para este nodo");
                });

        SimulationNode nextNode = resolveNextNode(request.nextNodeId(), node);

        NodeOption option = new NodeOption();
        option.setNode(node);
        option.setOptionCode(optionCode);
        option.setOptionText(clean(request.optionText()));
        option.setOptionDescription(cleanNullable(request.optionDescription()));
        option.setFeedbackText(cleanNullable(request.feedbackText()));
        option.setScoreValue(cleanScore(request.scoreValue()));
        option.setDisplayOrder(request.displayOrder());
        option.setNextNode(nextNode);
        option.setIsActive(request.isActive() != null ? request.isActive() : true);

        return toResponse(nodeOptionRepository.save(option));
    }

    @Override
    public NodeOptionResponse update(Long id, NodeOptionRequest request) {
        NodeOption option = getOptionById(id);
        SimulationNode node = getNodeById(request.nodeId());
        validateBaseNode(node);

        String optionCode = normalizeCode(request.optionCode());

        nodeOptionRepository.findByNodeIdAndOptionCode(node.getId(), optionCode)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Ya existe una opción con ese código para este nodo");
                    }
                });

        SimulationNode nextNode = resolveNextNode(request.nextNodeId(), node);

        option.setNode(node);
        option.setOptionCode(optionCode);
        option.setOptionText(clean(request.optionText()));
        option.setOptionDescription(cleanNullable(request.optionDescription()));
        option.setFeedbackText(cleanNullable(request.feedbackText()));
        option.setScoreValue(cleanScore(request.scoreValue()));
        option.setDisplayOrder(request.displayOrder());
        option.setNextNode(nextNode);

        if (request.isActive() != null) {
            option.setIsActive(request.isActive());
        }

        return toResponse(nodeOptionRepository.save(option));
    }

    @Override
    public void delete(Long id) {
        NodeOption option = getOptionById(id);
        option.setIsActive(false);
        nodeOptionRepository.save(option);
    }

    private NodeOption getOptionById(Long id) {
        return nodeOptionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Opción no encontrada"));
    }

    private SimulationNode getNodeById(Long id) {
        return simulationNodeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nodo no encontrado"));
    }

    private void validateNodeExists(Long nodeId) {
        if (!simulationNodeRepository.existsById(nodeId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Nodo no encontrado");
        }
    }

    private void validateBaseNode(SimulationNode node) {
        if (Boolean.FALSE.equals(node.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede usar un nodo inactivo");
        }

        if (node.getNodeType() != NodeType.DECISION) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se pueden registrar opciones en nodos de tipo DECISION");
        }
    }

    private SimulationNode resolveNextNode(Long nextNodeId, SimulationNode baseNode) {
        if (nextNodeId == null) {
            return null;
        }

        SimulationNode nextNode = getNodeById(nextNodeId);

        if (Boolean.FALSE.equals(nextNode.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede usar un nextNode inactivo");
        }

        if (!nextNode.getSimulation().getId().equals(baseNode.getSimulation().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nextNode debe pertenecer a la misma simulación");
        }

        return nextNode;
    }

    private NodeOptionResponse toResponse(NodeOption option) {
        Long nextNodeId = null;
        String nextNodeCode = null;
        String nextNodeTitle = null;

        if (option.getNextNode() != null) {
            nextNodeId = option.getNextNode().getId();
            nextNodeCode = option.getNextNode().getNodeCode();
            nextNodeTitle = option.getNextNode().getTitle();
        }

        return new NodeOptionResponse(
                option.getId(),
                option.getNode().getId(),
                option.getNode().getNodeCode(),
                option.getNode().getTitle(),
                option.getNode().getSimulation().getId(),
                option.getNode().getSimulation().getCode(),
                option.getNode().getSimulation().getTitle(),
                option.getOptionCode(),
                option.getOptionText(),
                option.getOptionDescription(),
                option.getFeedbackText(),
                option.getScoreValue(),
                option.getDisplayOrder(),
                nextNodeId,
                nextNodeCode,
                nextNodeTitle,
                option.getIsActive(),
                option.getCreatedAt(),
                option.getUpdatedAt()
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

    private BigDecimal cleanScore(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value;
    }
}