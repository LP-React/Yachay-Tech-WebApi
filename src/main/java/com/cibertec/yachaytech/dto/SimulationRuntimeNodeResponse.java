package com.cibertec.yachaytech.dto;

import java.util.List;

import com.cibertec.yachaytech.enums.NodeType;

public record SimulationRuntimeNodeResponse(
        Long nodeId,
        Long phaseId,
        String phaseCode,
        String phaseTitle,
        String nodeCode,
        String title,
        NodeType nodeType,
        String promptText,
        String contentText,
        Boolean shuffleOptions,
        Boolean isFinalNode,
        List<SimulationRuntimeOptionResponse> options
) {
}