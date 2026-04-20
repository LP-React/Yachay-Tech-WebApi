package com.cibertec.yachaytech.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SimulationRequest(
        @NotNull Long courseId,
        @NotBlank @Size(max = 30) String code,
        @NotBlank @Size(max = 180) String title,
        String description,
        @Size(max = 20) String version,
        Boolean isActive
) {
}