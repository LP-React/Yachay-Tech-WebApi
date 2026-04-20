package com.cibertec.yachaytech.dto;

import com.cibertec.yachaytech.enums.CourseRole;

import jakarta.validation.constraints.NotNull;

public record CourseEnrollmentRequest(
        @NotNull Long courseId,
        @NotNull Long userId,
        @NotNull CourseRole courseRole,
        Boolean isActive
) {
}