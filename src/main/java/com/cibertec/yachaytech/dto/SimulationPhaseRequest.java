package com.cibertec.yachaytech.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SimulationPhaseRequest(
        @NotNull Long simulationId,
        @NotNull @Positive Integer phaseNumber,
        @NotBlank @Size(max = 30) String phaseCode,
        @NotBlank @Size(max = 180) String title,
        String description,
        Boolean isActive
) {
}