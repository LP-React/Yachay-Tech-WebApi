package com.cibertec.yachaytech.dto;

import java.time.LocalDateTime;

public record CourseResponse(
        Long id,
        String code,
        String name,
        String description,
        Boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}