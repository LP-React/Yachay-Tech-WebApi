package com.cibertec.yachaytech.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NodeOptionRequest(
        @NotNull Long nodeId,
        @NotBlank @Size(max = 50) String optionCode,
        @NotBlank @Size(max = 255) String optionText,
        String optionDescription,
        String feedbackText,
        @NotNull BigDecimal scoreValue,
        @NotNull @Positive Integer displayOrder,
        Long nextNodeId,
        Boolean isActive
) {
}