package com.cibertec.yachaytech.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.cibertec.yachaytech.enums.AttemptStatus;

public record TeacherAttemptDetailResponse(
        Long attemptId,
        Long simulationId,
        String simulationCode,
        String simulationTitle,
        Long courseId,
        String courseCode,
        String courseName,
        Long studentId,
        String studentFullName,
        String studentEmail,
        AttemptStatus status,
        BigDecimal totalScore,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        String currentNodeCode,
        String currentNodeTitle,
        Long finalResultLevelId,
        String finalResultLevelCode,
        String finalResultTitle,
        String finalFeedbackText,
        String companyResponseText
) {
}