package com.cibertec.yachaytech.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.cibertec.yachaytech.enums.AttemptStatus;

public record StudentAttemptResponse(
        Long attemptId,
        Long simulationId,
        String simulationCode,
        String simulationTitle,
        Long studentId,
        String studentFullName,
        AttemptStatus status,
        BigDecimal totalScore,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        Long finalResultLevelId,
        String finalResultLevelCode,
        String finalResultTitle,
        String finalFeedbackText,
        String companyResponseText,
        SimulationRuntimeNodeResponse currentNode
) {
}