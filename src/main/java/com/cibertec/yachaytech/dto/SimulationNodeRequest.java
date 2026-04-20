package com.cibertec.yachaytech.dto;

import com.cibertec.yachaytech.enums.NodeType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SimulationNodeRequest(
        @NotNull Long simulationId,
        Long phaseId,
        @NotBlank @Size(max = 50) String nodeCode,
        @NotBlank @Size(max = 180) String title,
        @NotNull NodeType nodeType,
        String promptText,
        String contentText,
        @NotNull @Positive Integer displayOrder,
        Boolean isInitialNode,
        Boolean isFinalNode,
        Boolean shuffleOptions,
        Boolean isActive
) {
}