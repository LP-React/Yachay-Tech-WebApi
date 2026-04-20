package com.cibertec.yachaytech.dto;

import java.time.LocalDateTime;

import com.cibertec.yachaytech.enums.NodeType;

public record SimulationNodeResponse(
        Long id,
        Long simulationId,
        String simulationCode,
        String simulationTitle,
        Long phaseId,
        String phaseCode,
        String phaseTitle,
        String nodeCode,
        String title,
        NodeType nodeType,
        String promptText,
        String contentText,
        Integer displayOrder,
        Boolean isInitialNode,
        Boolean isFinalNode,
        Boolean shuffleOptions,
        Boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}