package com.cibertec.yachaytech.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SimulationResultLevelResponse(
        Long id,
        Long simulationId,
        String simulationCode,
        String simulationTitle,
        String levelCode,
        String title,
        BigDecimal minScore,
        BigDecimal maxScore,
        String positiveFeedbackText,
        String companyResponseText,
        Integer displayOrder,
        Boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}