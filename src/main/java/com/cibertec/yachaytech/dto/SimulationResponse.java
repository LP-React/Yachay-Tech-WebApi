package com.cibertec.yachaytech.dto;

import java.time.LocalDateTime;

public record SimulationResponse(
        Long id,
        Long courseId,
        String courseCode,
        String courseName,
        String code,
        String title,
        String description,
        String version,
        Boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}