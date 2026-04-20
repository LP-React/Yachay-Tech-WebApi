package com.cibertec.yachaytech.dto;

import java.time.LocalDateTime;

public record LoginResponse(
        Long userId,
        String fullName,
        String email,
        String roleCode,
        String roleName,
        Boolean active,
        LocalDateTime loginAt,
        String message
) {
}