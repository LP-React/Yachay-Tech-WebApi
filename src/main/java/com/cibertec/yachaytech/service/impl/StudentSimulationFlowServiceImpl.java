package com.cibertec.yachaytech.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.SimulationRuntimeNodeResponse;
import com.cibertec.yachaytech.dto.SimulationRuntimeOptionResponse;
import com.cibertec.yachaytech.dto.StartSimulationAttemptRequest;
import com.cibertec.yachaytech.dto.StudentAttemptResponse;
import com.cibertec.yachaytech.dto.SubmitAttemptOptionRequest;
import com.cibertec.yachaytech.entity.AttemptStep;
import com.cibertec.yachaytech.entity.CourseEnrollment;
import com.cibertec.yachaytech.entity.NodeOption;
import com.cibertec.yachaytech.entity.Simulation;
import com.cibertec.yachaytech.entity.SimulationAttempt;
import com.cibertec.yachaytech.entity.SimulationNode;
import com.cibertec.yachaytech.entity.SimulationResultLevel;
import com.cibertec.yachaytech.entity.User;
import com.cibertec.yachaytech.enums.AttemptStatus;
import com.cibertec.yachaytech.enums.CourseRole;
import com.cibertec.yachaytech.enums.NodeType;
import com.cibertec.yachaytech.repository.AttemptStepRepository;
import com.cibertec.yachaytech.repository.CourseEnrollmentRepository;
import com.cibertec.yachaytech.repository.NodeOptionRepository;
import com.cibertec.yachaytech.repository.SimulationAttemptRepository;
import com.cibertec.yachaytech.repository.SimulationNodeRepository;
import com.cibertec.yachaytech.repository.SimulationRepository;
import com.cibertec.yachaytech.repository.SimulationResultLevelRepository;
import com.cibertec.yachaytech.repository.UserRepository;
import com.cibertec.yachaytech.service.StudentSimulationFlowService;

@Service
@Transactional
public class StudentSimulationFlowServiceImpl implements StudentSimulationFlowService {

    private final SimulationAttemptRepository simulationAttemptRepository;
    private final SimulationRepository simulationRepository;
    private final UserRepository userRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final SimulationNodeRepository simulationNodeRepository;
    private final NodeOptionRepository nodeOptionRepository;
    private final AttemptStepRepository attemptStepRepository;
    private final SimulationResultLevelRepository simulationResultLevelRepository;

    public StudentSimulationFlowServiceImpl(
            SimulationAttemptRepository simulationAttemptRepository,
            SimulationRepository simulationRepository,
            UserRepository userRepository,
            CourseEnrollmentRepository courseEnrollmentRepository,
            SimulationNodeRepository simulationNodeRepository,
            NodeOptionRepository nodeOptionRepository,
            AttemptStepRepository attemptStepRepository,
            SimulationResultLevelRepository simulationResultLevelRepository) {
        this.simulationAttemptRepository = simulationAttemptRepository;
        this.simulationRepository = simulationRepository;
        this.userRepository = userRepository;
        this.courseEnrollmentRepository = courseEnrollmentRepository;
        this.simulationNodeRepository = simulationNodeRepository;
        this.nodeOptionRepository = nodeOptionRepository;
        this.attemptStepRepository = attemptStepRepository;
        this.simulationResultLevelRepository = simulationResultLevelRepository;
    }

    @Override
    public StudentAttemptResponse startOrResume(StartSimulationAttemptRequest request) {
        Simulation simulation = getSimulationById(request.simulationId());
        User student = getUserById(request.studentId());

        validateSimulationIsActive(simulation);
        validateStudent(student);
        validateEnrollment(simulation, student);

        Optional<SimulationAttempt> existingAttempt =
                simulationAttemptRepository.findBySimulationIdAndStudentIdAndStatus(
                        simulation.getId(),
                        student.getId(),
                        AttemptStatus.IN_PROGRESS);

        if (existingAttempt.isPresent()) {
            return toResponse(existingAttempt.get());
        }

        SimulationNode initialNode = simulationNodeRepository
                .findBySimulationIdAndIsInitialNodeTrueAndIsActiveTrue(simulation.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La simulación no tiene un nodo inicial activo configurado"));

        SimulationAttempt attempt = new SimulationAttempt();
        attempt.setSimulation(simulation);
        attempt.setStudent(student);
        attempt.setStatus(AttemptStatus.IN_PROGRESS);
        attempt.setCurrentNode(initialNode);
        attempt.setTotalScore(BigDecimal.ZERO);

        SimulationAttempt saved = simulationAttemptRepository.save(attempt);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentAttemptResponse getAttempt(Long attemptId) {
        return toResponse(getAttemptById(attemptId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentAttemptResponse> findAttemptsByStudent(Long studentId) {
        validateUserExists(studentId);

        return simulationAttemptRepository.findByStudentIdOrderByStartedAtDesc(studentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public StudentAttemptResponse answer(Long attemptId, SubmitAttemptOptionRequest request) {
        SimulationAttempt attempt = getAttemptById(attemptId);
        validateAttemptInProgress(attempt);

        SimulationNode currentNode = getCurrentNodeOrThrow(attempt);

        if (currentNode.getNodeType() != NodeType.DECISION) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nodo actual no es de tipo DECISION. Usa el endpoint de continuar");
        }

        NodeOption option = getOptionById(request.optionId());

        if (Boolean.FALSE.equals(option.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La opción seleccionada está inactiva");
        }

        if (!option.getNode().getId().equals(currentNode.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La opción no pertenece al nodo actual del intento");
        }

        AttemptStep step = new AttemptStep();
        step.setAttempt(attempt);
        step.setStepNumber(nextStepNumber(attempt.getId()));
        step.setNode(currentNode);
        step.setOption(option);
        step.setNextNodeSnapshot(option.getNextNode());
        step.setScoreAwarded(option.getScoreValue());

        attemptStepRepository.save(step);

        SimulationAttempt updatedAttempt = reloadAttempt(attempt.getId());
        updatedAttempt = finalizeIfNeeded(updatedAttempt);

        return toResponse(updatedAttempt);
    }

    @Override
    public StudentAttemptResponse continueNode(Long attemptId) {
        SimulationAttempt attempt = getAttemptById(attemptId);
        validateAttemptInProgress(attempt);

        SimulationNode currentNode = getCurrentNodeOrThrow(attempt);

        if (currentNode.getNodeType() == NodeType.DECISION) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nodo actual es DECISION. Debes responder una opción");
        }

        if (Boolean.TRUE.equals(currentNode.getIsFinalNode())) {
            SimulationAttempt finalized = finalizeIfNeeded(attempt);
            return toResponse(finalized);
        }

        SimulationNode nextNode = simulationNodeRepository
                .findFirstBySimulationIdAndDisplayOrderGreaterThanAndIsActiveTrueOrderByDisplayOrderAsc(
                        currentNode.getSimulation().getId(),
                        currentNode.getDisplayOrder())
                .orElse(null);

        AttemptStep step = new AttemptStep();
        step.setAttempt(attempt);
        step.setStepNumber(nextStepNumber(attempt.getId()));
        step.setNode(currentNode);
        step.setNextNodeSnapshot(nextNode);
        step.setScoreAwarded(BigDecimal.ZERO);

        attemptStepRepository.save(step);

        SimulationAttempt updatedAttempt = reloadAttempt(attempt.getId());
        updatedAttempt = finalizeIfNeeded(updatedAttempt);

        return toResponse(updatedAttempt);
    }

    private SimulationAttempt finalizeIfNeeded(SimulationAttempt attempt) {
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            return attempt;
        }

        boolean shouldFinish =
                attempt.getCurrentNode() == null
                || Boolean.TRUE.equals(attempt.getCurrentNode().getIsFinalNode());

        if (!shouldFinish) {
            return attempt;
        }

        SimulationResultLevel finalLevel = resolveFinalResultLevel(
                attempt.getSimulation().getId(),
                attempt.getTotalScore());

        attempt.setStatus(AttemptStatus.COMPLETED);
        attempt.setCompletedAt(LocalDateTime.now());

        if (finalLevel != null) {
            attempt.setFinalResultLevel(finalLevel);
            attempt.setFinalFeedbackText(finalLevel.getPositiveFeedbackText());
            attempt.setCompanyResponseText(finalLevel.getCompanyResponseText());
        }

        return simulationAttemptRepository.save(attempt);
    }

    private SimulationResultLevel resolveFinalResultLevel(Long simulationId, BigDecimal totalScore) {
        List<SimulationResultLevel> activeLevels =
                simulationResultLevelRepository.findBySimulationIdAndIsActiveTrueOrderByDisplayOrderAsc(simulationId);

        for (SimulationResultLevel level : activeLevels) {
            boolean match =
                    totalScore.compareTo(level.getMinScore()) >= 0
                    && totalScore.compareTo(level.getMaxScore()) <= 0;

            if (match) {
                return level;
            }
        }

        return null;
    }

    private SimulationAttempt getAttemptById(Long attemptId) {
        return simulationAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Intento no encontrado"));
    }

    private SimulationAttempt reloadAttempt(Long attemptId) {
        return simulationAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Intento no encontrado luego de actualizar"));
    }

    private Simulation getSimulationById(Long simulationId) {
        return simulationRepository.findById(simulationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Simulación no encontrada"));
    }

    private User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"));
    }

    private NodeOption getOptionById(Long optionId) {
        return nodeOptionRepository.findById(optionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Opción no encontrada"));
    }

    private void validateUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado");
        }
    }

    private void validateSimulationIsActive(Simulation simulation) {
        if (Boolean.FALSE.equals(simulation.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede iniciar una simulación inactiva");
        }
    }

    private void validateStudent(User student) {
        if (Boolean.FALSE.equals(student.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estudiante está inactivo");
        }

        if (!"ESTUDIANTE".equalsIgnoreCase(student.getRole().getCode())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo un usuario con rol ESTUDIANTE puede ejecutar la simulación");
        }
    }

    private void validateEnrollment(Simulation simulation, User student) {
        CourseEnrollment enrollment = courseEnrollmentRepository
                .findByCourseIdAndUserIdAndCourseRole(
                        simulation.getCourse().getId(),
                        student.getId(),
                        CourseRole.ESTUDIANTE)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El estudiante no está matriculado en el curso de la simulación"));

        if (Boolean.FALSE.equals(enrollment.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La matrícula del estudiante en este curso está inactiva");
        }
    }

    private void validateAttemptInProgress(SimulationAttempt attempt) {
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El intento ya no está en progreso");
        }
    }

    private SimulationNode getCurrentNodeOrThrow(SimulationAttempt attempt) {
        if (attempt.getCurrentNode() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El intento no tiene nodo actual");
        }
        return attempt.getCurrentNode();
    }

    private Integer nextStepNumber(Long attemptId) {
        return attemptStepRepository.findTopByAttemptIdOrderByStepNumberDesc(attemptId)
                .map(last -> last.getStepNumber() + 1)
                .orElse(1);
    }

    private StudentAttemptResponse toResponse(SimulationAttempt attempt) {
        Long finalResultLevelId = null;
        String finalResultLevelCode = null;
        String finalResultTitle = null;

        if (attempt.getFinalResultLevel() != null) {
            finalResultLevelId = attempt.getFinalResultLevel().getId();
            finalResultLevelCode = attempt.getFinalResultLevel().getLevelCode();
            finalResultTitle = attempt.getFinalResultLevel().getTitle();
        }

        return new StudentAttemptResponse(
                attempt.getId(),
                attempt.getSimulation().getId(),
                attempt.getSimulation().getCode(),
                attempt.getSimulation().getTitle(),
                attempt.getStudent().getId(),
                attempt.getStudent().getNames() + " " + attempt.getStudent().getLastNames(),
                attempt.getStatus(),
                attempt.getTotalScore(),
                attempt.getStartedAt(),
                attempt.getCompletedAt(),
                finalResultLevelId,
                finalResultLevelCode,
                finalResultTitle,
                attempt.getFinalFeedbackText(),
                attempt.getCompanyResponseText(),
                buildCurrentNode(attempt.getCurrentNode())
        );
    }

    private SimulationRuntimeNodeResponse buildCurrentNode(SimulationNode node) {
        if (node == null) {
            return null;
        }

        Long phaseId = null;
        String phaseCode = null;
        String phaseTitle = null;

        if (node.getPhase() != null) {
            phaseId = node.getPhase().getId();
            phaseCode = node.getPhase().getPhaseCode();
            phaseTitle = node.getPhase().getTitle();
        }

        List<SimulationRuntimeOptionResponse> options = Collections.emptyList();

        if (node.getNodeType() == NodeType.DECISION) {
            options = nodeOptionRepository.findByNodeIdAndIsActiveTrueOrderByDisplayOrderAsc(node.getId())
                    .stream()
                    .map(option -> new SimulationRuntimeOptionResponse(
                            option.getId(),
                            option.getOptionCode(),
                            option.getOptionText(),
                            option.getOptionDescription(),
                            option.getDisplayOrder()))
                    .toList();
        }

        return new SimulationRuntimeNodeResponse(
                node.getId(),
                phaseId,
                phaseCode,
                phaseTitle,
                node.getNodeCode(),
                node.getTitle(),
                node.getNodeType(),
                node.getPromptText(),
                node.getContentText(),
                node.getShuffleOptions(),
                node.getIsFinalNode(),
                options
        );
    }
}