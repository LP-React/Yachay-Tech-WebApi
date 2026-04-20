package com.cibertec.yachaytech.dto;

import jakarta.validation.constraints.NotNull;

public record SubmitAttemptOptionRequest(
        @NotNull Long optionId
) {
}