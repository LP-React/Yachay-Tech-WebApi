package com.cibertec.yachaytech.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(
        @NotNull Long roleId,
        @NotBlank @Size(max = 150) String names,
        @NotBlank @Size(max = 150) String lastNames,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @Size(max = 30) String institutionalCode,
        @Size(max = 30) String phone,
        Boolean isActive
) {
}