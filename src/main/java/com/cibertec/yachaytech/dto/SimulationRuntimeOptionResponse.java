package com.cibertec.yachaytech.dto;

public record SimulationRuntimeOptionResponse(
        Long optionId,
        String optionCode,
        String optionText,
        String optionDescription,
        Integer displayOrder
) {
}