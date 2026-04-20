package com.cibertec.yachaytech.dto;

import java.time.LocalDateTime;

import com.cibertec.yachaytech.enums.CourseRole;

public record CourseEnrollmentResponse(
        Long id,
        Long courseId,
        String courseCode,
        String courseName,
        Long userId,
        String userFullName,
        String userEmail,
        Long roleId,
        String systemRoleCode,
        String systemRoleName,
        CourseRole courseRole,
        Boolean isActive,
        LocalDateTime enrolledAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}