package com.cibertec.yachaytech.dto;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        Long roleId,
        String roleCode,
        String roleName,
        String names,
        String lastNames,
        String email,
        String institutionalCode,
        String phone,
        Boolean isActive,
        LocalDateTime lastLoginAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}