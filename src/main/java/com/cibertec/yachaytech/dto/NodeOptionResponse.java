package com.cibertec.yachaytech.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record NodeOptionResponse(
        Long id,
        Long nodeId,
        String nodeCode,
        String nodeTitle,
        Long simulationId,
        String simulationCode,
        String simulationTitle,
        String optionCode,
        String optionText,
        String optionDescription,
        String feedbackText,
        BigDecimal scoreValue,
        Integer displayOrder,
        Long nextNodeId,
        String nextNodeCode,
        String nextNodeTitle,
        Boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}