package com.cibertec.yachaytech.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record AttemptReviewRequest(
        @NotNull Long attemptId,
        @NotNull Long teacherId,
        @DecimalMin(value = "0.00") @DecimalMax(value = "20.00") BigDecimal manualScore,
        String comments
) {
}