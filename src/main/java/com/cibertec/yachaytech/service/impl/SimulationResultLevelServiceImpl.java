package com.cibertec.yachaytech.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.SimulationResultLevelRequest;
import com.cibertec.yachaytech.dto.SimulationResultLevelResponse;
import com.cibertec.yachaytech.entity.Simulation;
import com.cibertec.yachaytech.entity.SimulationResultLevel;
import com.cibertec.yachaytech.repository.SimulationRepository;
import com.cibertec.yachaytech.repository.SimulationResultLevelRepository;
import com.cibertec.yachaytech.service.SimulationResultLevelService;

@Service
@Transactional
public class SimulationResultLevelServiceImpl implements SimulationResultLevelService {

    private final SimulationResultLevelRepository simulationResultLevelRepository;
    private final SimulationRepository simulationRepository;

    public SimulationResultLevelServiceImpl(
            SimulationResultLevelRepository simulationResultLevelRepository,
            SimulationRepository simulationRepository) {
        this.simulationResultLevelRepository = simulationResultLevelRepository;
        this.simulationRepository = simulationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationResultLevelResponse> findAll() {
        return simulationResultLevelRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SimulationResultLevelResponse findById(Long id) {
        return toResponse(getResultLevelById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationResultLevelResponse> findBySimulationId(Long simulationId) {
        validateSimulationExists(simulationId);

        return simulationResultLevelRepository.findBySimulationIdOrderByDisplayOrderAsc(simulationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public SimulationResultLevelResponse create(SimulationResultLevelRequest request) {
        Simulation simulation = getSimulationById(request.simulationId());
        validateSimulationIsActive(simulation);
        validateScoreRange(request.minScore(), request.maxScore());

        String levelCode = normalizeCode(request.levelCode());
        boolean willBeActive = request.isActive() != null ? request.isActive() : true;

        simulationResultLevelRepository.findBySimulationIdAndLevelCode(simulation.getId(), levelCode)
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Ya existe un nivel de resultado con ese código para esta simulación");
                });

        validateRangeOverlap(simulation.getId(), request.minScore(), request.maxScore(), null, willBeActive);

        SimulationResultLevel resultLevel = new SimulationResultLevel();
        resultLevel.setSimulation(simulation);
        resultLevel.setLevelCode(levelCode);
        resultLevel.setTitle(clean(request.title()));
        resultLevel.setMinScore(request.minScore());
        resultLevel.setMaxScore(request.maxScore());
        resultLevel.setPositiveFeedbackText(cleanNullable(request.positiveFeedbackText()));
        resultLevel.setCompanyResponseText(cleanNullable(request.companyResponseText()));
        resultLevel.setDisplayOrder(request.displayOrder());
        resultLevel.setIsActive(willBeActive);

        return toResponse(simulationResultLevelRepository.save(resultLevel));
    }

    @Override
    public SimulationResultLevelResponse update(Long id, SimulationResultLevelRequest request) {
        SimulationResultLevel resultLevel = getResultLevelById(id);
        Simulation simulation = getSimulationById(request.simulationId());
        validateSimulationIsActive(simulation);
        validateScoreRange(request.minScore(), request.maxScore());

        String levelCode = normalizeCode(request.levelCode());
        boolean willBeActive = request.isActive() != null ? request.isActive() : resultLevel.getIsActive();

        simulationResultLevelRepository.findBySimulationIdAndLevelCode(simulation.getId(), levelCode)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Ya existe un nivel de resultado con ese código para esta simulación");
                    }
                });

        validateRangeOverlap(simulation.getId(), request.minScore(), request.maxScore(), id, willBeActive);

        resultLevel.setSimulation(simulation);
        resultLevel.setLevelCode(levelCode);
        resultLevel.setTitle(clean(request.title()));
        resultLevel.setMinScore(request.minScore());
        resultLevel.setMaxScore(request.maxScore());
        resultLevel.setPositiveFeedbackText(cleanNullable(request.positiveFeedbackText()));
        resultLevel.setCompanyResponseText(cleanNullable(request.companyResponseText()));
        resultLevel.setDisplayOrder(request.displayOrder());

        if (request.isActive() != null) {
            resultLevel.setIsActive(request.isActive());
        }

        return toResponse(simulationResultLevelRepository.save(resultLevel));
    }

    @Override
    public void delete(Long id) {
        SimulationResultLevel resultLevel = getResultLevelById(id);
        resultLevel.setIsActive(false);
        simulationResultLevelRepository.save(resultLevel);
    }

    private SimulationResultLevel getResultLevelById(Long id) {
        return simulationResultLevelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nivel de resultado no encontrado"));
    }

    private Simulation getSimulationById(Long id) {
        return simulationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Simulación no encontrada"));
    }

    private void validateSimulationExists(Long simulationId) {
        if (!simulationRepository.existsById(simulationId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Simulación no encontrada");
        }
    }

    private void validateSimulationIsActive(Simulation simulation) {
        if (Boolean.FALSE.equals(simulation.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede usar una simulación inactiva");
        }
    }

    private void validateScoreRange(BigDecimal minScore, BigDecimal maxScore) {
        if (minScore.compareTo(maxScore) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "minScore no puede ser mayor que maxScore");
        }
    }

    private void validateRangeOverlap(Long simulationId,
                                      BigDecimal minScore,
                                      BigDecimal maxScore,
                                      Long currentId,
                                      boolean willBeActive) {
        if (!willBeActive) {
            return;
        }

        List<SimulationResultLevel> activeLevels =
                simulationResultLevelRepository.findBySimulationIdAndIsActiveTrueOrderByDisplayOrderAsc(simulationId);

        for (SimulationResultLevel existing : activeLevels) {
            if (currentId != null && existing.getId().equals(currentId)) {
                continue;
            }

            boolean overlaps =
                    minScore.compareTo(existing.getMaxScore()) <= 0
                    && maxScore.compareTo(existing.getMinScore()) >= 0;

            if (overlaps) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El rango de puntaje se superpone con otro nivel activo de la simulación");
            }
        }
    }

    private SimulationResultLevelResponse toResponse(SimulationResultLevel resultLevel) {
        return new SimulationResultLevelResponse(
                resultLevel.getId(),
                resultLevel.getSimulation().getId(),
                resultLevel.getSimulation().getCode(),
                resultLevel.getSimulation().getTitle(),
                resultLevel.getLevelCode(),
                resultLevel.getTitle(),
                resultLevel.getMinScore(),
                resultLevel.getMaxScore(),
                resultLevel.getPositiveFeedbackText(),
                resultLevel.getCompanyResponseText(),
                resultLevel.getDisplayOrder(),
                resultLevel.getIsActive(),
                resultLevel.getCreatedAt(),
                resultLevel.getUpdatedAt()
        );
    }

    private String normalizeCode(String code) {
        return code == null ? null : code.trim().toUpperCase();
    }

    private String clean(String value) {
        return value == null ? null : value.trim();
    }

    private String cleanNullable(String value) {
        if (value == null) {
            return null;
        }

        String cleaned = value.trim();
        return cleaned.isEmpty() ? null : cleaned;
    }
}