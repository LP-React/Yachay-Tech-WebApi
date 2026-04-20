package com.cibertec.yachaytech.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AttemptReviewResponse(
        Long id,
        Long attemptId,
        Long teacherId,
        String teacherFullName,
        String teacherEmail,
        BigDecimal manualScore,
        String comments,
        LocalDateTime reviewedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}