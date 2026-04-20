package com.cibertec.yachaytech.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SimulationResultLevelRequest(
        @NotNull Long simulationId,
        @NotBlank @Size(max = 30) String levelCode,
        @NotBlank @Size(max = 120) String title,
        @NotNull @DecimalMin(value = "0.00") BigDecimal minScore,
        @NotNull @DecimalMin(value = "0.00") BigDecimal maxScore,
        String positiveFeedbackText,
        String companyResponseText,
        @NotNull @Positive Integer displayOrder,
        Boolean isActive
) {
}