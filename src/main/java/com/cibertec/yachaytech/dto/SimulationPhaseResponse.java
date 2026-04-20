package com.cibertec.yachaytech.dto;

import java.time.LocalDateTime;

public record SimulationPhaseResponse(
        Long id,
        Long simulationId,
        String simulationCode,
        String simulationTitle,
        Integer phaseNumber,
        String phaseCode,
        String title,
        String description,
        Boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}