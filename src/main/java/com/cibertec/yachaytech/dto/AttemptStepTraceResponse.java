package com.cibertec.yachaytech.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AttemptStepTraceResponse(
        Long stepId,
        Integer stepNumber,
        Long phaseId,
        String phaseTitle,
        Long nodeId,
        String nodeCode,
        String nodeTitleSnapshot,
        Long optionId,
        String optionCode,
        String optionTextSnapshot,
        Long nextNodeId,
        String nextNodeCode,
        String nextNodeTitle,
        BigDecimal scoreAwarded,
        String feedbackSnapshot,
        LocalDateTime decisionTakenAt
) {
}