package com.cibertec.yachaytech.dto;

import jakarta.validation.constraints.NotNull;

public record StartSimulationAttemptRequest(
        @NotNull Long simulationId,
        @NotNull Long studentId
) {
}