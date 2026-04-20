package com.cibertec.yachaytech.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.AttemptReviewRequest;
import com.cibertec.yachaytech.dto.AttemptReviewResponse;
import com.cibertec.yachaytech.dto.AttemptStepTraceResponse;
import com.cibertec.yachaytech.dto.TeacherAttemptDetailResponse;
import com.cibertec.yachaytech.dto.TeacherAttemptSummaryResponse;
import com.cibertec.yachaytech.entity.AttemptReview;
import com.cibertec.yachaytech.entity.AttemptStep;
import com.cibertec.yachaytech.entity.CourseEnrollment;
import com.cibertec.yachaytech.entity.Simulation;
import com.cibertec.yachaytech.entity.SimulationAttempt;
import com.cibertec.yachaytech.entity.User;
import com.cibertec.yachaytech.enums.AttemptStatus;
import com.cibertec.yachaytech.enums.CourseRole;
import com.cibertec.yachaytech.repository.AttemptReviewRepository;
import com.cibertec.yachaytech.repository.AttemptStepRepository;
import com.cibertec.yachaytech.repository.CourseEnrollmentRepository;
import com.cibertec.yachaytech.repository.CourseRepository;
import com.cibertec.yachaytech.repository.SimulationAttemptRepository;
import com.cibertec.yachaytech.repository.SimulationRepository;
import com.cibertec.yachaytech.repository.UserRepository;
import com.cibertec.yachaytech.service.TeacherConsultationService;

@Service
@Transactional
public class TeacherConsultationServiceImpl implements TeacherConsultationService {

    private final SimulationAttemptRepository simulationAttemptRepository;
    private final AttemptStepRepository attemptStepRepository;
    private final AttemptReviewRepository attemptReviewRepository;
    private final SimulationRepository simulationRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;

    public TeacherConsultationServiceImpl(
            SimulationAttemptRepository simulationAttemptRepository,
            AttemptStepRepository attemptStepRepository,
            AttemptReviewRepository attemptReviewRepository,
            SimulationRepository simulationRepository,
            CourseRepository courseRepository,
            UserRepository userRepository,
            CourseEnrollmentRepository courseEnrollmentRepository) {
        this.simulationAttemptRepository = simulationAttemptRepository;
        this.attemptStepRepository = attemptStepRepository;
        this.attemptReviewRepository = attemptReviewRepository;
        this.simulationRepository = simulationRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.courseEnrollmentRepository = courseEnrollmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherAttemptSummaryResponse> findAttemptsByCourse(Long teacherId, Long courseId) {
        validateTeacherCanAccessCourse(teacherId, courseId);

        return simulationAttemptRepository.findBySimulationCourseIdOrderByStartedAtDesc(courseId)
                .stream()
                .map(this::toAttemptSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherAttemptSummaryResponse> findAttemptsBySimulation(Long teacherId, Long simulationId) {
        Simulation simulation = getSimulationById(simulationId);
        validateTeacherCanAccessCourse(teacherId, simulation.getCourse().getId());

        return simulationAttemptRepository.findBySimulationIdOrderByStartedAtDesc(simulationId)
                .stream()
                .map(this::toAttemptSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherAttemptDetailResponse getAttemptDetail(Long teacherId, Long attemptId) {
        SimulationAttempt attempt = getAttemptById(attemptId);
        validateTeacherCanAccessCourse(teacherId, attempt.getSimulation().getCourse().getId());

        return toAttemptDetail(attempt);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttemptStepTraceResponse> getAttemptTrace(Long teacherId, Long attemptId) {
        SimulationAttempt attempt = getAttemptById(attemptId);
        validateTeacherCanAccessCourse(teacherId, attempt.getSimulation().getCourse().getId());

        return attemptStepRepository.findByAttemptIdOrderByStepNumberAsc(attemptId)
                .stream()
                .map(this::toStepTrace)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttemptReviewResponse> getAttemptReviews(Long teacherId, Long attemptId) {
        SimulationAttempt attempt = getAttemptById(attemptId);
        validateTeacherCanAccessCourse(teacherId, attempt.getSimulation().getCourse().getId());

        return attemptReviewRepository.findByAttemptIdOrderByReviewedAtDesc(attemptId)
                .stream()
                .map(this::toReviewResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttemptReviewResponse> findReviewsByTeacher(Long teacherId) {
        getTeacherById(teacherId);

        return attemptReviewRepository.findByTeacherIdOrderByReviewedAtDesc(teacherId)
                .stream()
                .map(this::toReviewResponse)
                .toList();
    }

    @Override
    public AttemptReviewResponse saveReview(AttemptReviewRequest request) {
        User teacher = getTeacherById(request.teacherId());
        SimulationAttempt attempt = getAttemptById(request.attemptId());

        validateTeacherCanAccessCourse(teacher.getId(), attempt.getSimulation().getCourse().getId());

        if (attempt.getStatus() != AttemptStatus.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se puede revisar un intento completado");
        }

        AttemptReview review = attemptReviewRepository
                .findByAttemptIdAndTeacherId(attempt.getId(), teacher.getId())
                .orElseGet(AttemptReview::new);

        review.setAttempt(attempt);
        review.setTeacher(teacher);
        review.setManualScore(request.manualScore());
        review.setComments(cleanNullable(request.comments()));

        return toReviewResponse(attemptReviewRepository.save(review));
    }

    private SimulationAttempt getAttemptById(Long attemptId) {
        return simulationAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Intento no encontrado"));
    }

    private Simulation getSimulationById(Long simulationId) {
        return simulationRepository.findById(simulationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Simulación no encontrada"));
    }

    private User getTeacherById(Long teacherId) {
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Docente no encontrado"));

        if (Boolean.FALSE.equals(teacher.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El docente está inactivo");
        }

        if (!"DOCENTE".equalsIgnoreCase(teacher.getRole().getCode())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El usuario indicado no tiene rol DOCENTE");
        }

        return teacher;
    }

    private void validateTeacherCanAccessCourse(Long teacherId, Long courseId) {
        getTeacherById(teacherId);

        if (!courseRepository.existsById(courseId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Curso no encontrado");
        }

        CourseEnrollment enrollment = courseEnrollmentRepository
                .findByCourseIdAndUserIdAndCourseRole(courseId, teacherId, CourseRole.DOCENTE)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "El docente no está matriculado como DOCENTE en este curso"));

        if (Boolean.FALSE.equals(enrollment.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La matrícula docente en este curso está inactiva");
        }
    }

    private TeacherAttemptSummaryResponse toAttemptSummary(SimulationAttempt attempt) {
        String finalResultLevelCode = null;
        String finalResultTitle = null;

        if (attempt.getFinalResultLevel() != null) {
            finalResultLevelCode = attempt.getFinalResultLevel().getLevelCode();
            finalResultTitle = attempt.getFinalResultLevel().getTitle();
        }

        return new TeacherAttemptSummaryResponse(
                attempt.getId(),
                attempt.getSimulation().getId(),
                attempt.getSimulation().getCode(),
                attempt.getSimulation().getTitle(),
                attempt.getSimulation().getCourse().getId(),
                attempt.getSimulation().getCourse().getCode(),
                attempt.getSimulation().getCourse().getName(),
                attempt.getStudent().getId(),
                attempt.getStudent().getNames() + " " + attempt.getStudent().getLastNames(),
                attempt.getStudent().getEmail(),
                attempt.getStatus(),
                attempt.getTotalScore(),
                attempt.getStartedAt(),
                attempt.getCompletedAt(),
                finalResultLevelCode,
                finalResultTitle
        );
    }

    private TeacherAttemptDetailResponse toAttemptDetail(SimulationAttempt attempt) {
        String currentNodeCode = null;
        String currentNodeTitle = null;
        Long finalResultLevelId = null;
        String finalResultLevelCode = null;
        String finalResultTitle = null;

        if (attempt.getCurrentNode() != null) {
            currentNodeCode = attempt.getCurrentNode().getNodeCode();
            currentNodeTitle = attempt.getCurrentNode().getTitle();
        }

        if (attempt.getFinalResultLevel() != null) {
            finalResultLevelId = attempt.getFinalResultLevel().getId();
            finalResultLevelCode = attempt.getFinalResultLevel().getLevelCode();
            finalResultTitle = attempt.getFinalResultLevel().getTitle();
        }

        return new TeacherAttemptDetailResponse(
                attempt.getId(),
                attempt.getSimulation().getId(),
                attempt.getSimulation().getCode(),
                attempt.getSimulation().getTitle(),
                attempt.getSimulation().getCourse().getId(),
                attempt.getSimulation().getCourse().getCode(),
                attempt.getSimulation().getCourse().getName(),
                attempt.getStudent().getId(),
                attempt.getStudent().getNames() + " " + attempt.getStudent().getLastNames(),
                attempt.getStudent().getEmail(),
                attempt.getStatus(),
                attempt.getTotalScore(),
                attempt.getStartedAt(),
                attempt.getCompletedAt(),
                currentNodeCode,
                currentNodeTitle,
                finalResultLevelId,
                finalResultLevelCode,
                finalResultTitle,
                attempt.getFinalFeedbackText(),
                attempt.getCompanyResponseText()
        );
    }

    private AttemptStepTraceResponse toStepTrace(AttemptStep step) {
        Long phaseId = null;
        String phaseTitle = null;
        Long nodeId = null;
        String nodeCode = null;
        Long optionId = null;
        String optionCode = null;
        Long nextNodeId = null;
        String nextNodeCode = null;
        String nextNodeTitle = null;

        if (step.getPhaseSnapshot() != null) {
            phaseId = step.getPhaseSnapshot().getId();
            phaseTitle = step.getPhaseSnapshot().getTitle();
        }

        if (step.getNode() != null) {
            nodeId = step.getNode().getId();
            nodeCode = step.getNode().getNodeCode();
        }

        if (step.getOption() != null) {
            optionId = step.getOption().getId();
            optionCode = step.getOption().getOptionCode();
        }

        if (step.getNextNodeSnapshot() != null) {
            nextNodeId = step.getNextNodeSnapshot().getId();
            nextNodeCode = step.getNextNodeSnapshot().getNodeCode();
            nextNodeTitle = step.getNextNodeSnapshot().getTitle();
        }

        return new AttemptStepTraceResponse(
                step.getId(),
                step.getStepNumber(),
                phaseId,
                phaseTitle,
                nodeId,
                nodeCode,
                step.getNodeTitleSnapshot(),
                optionId,
                optionCode,
                step.getOptionTextSnapshot(),
                nextNodeId,
                nextNodeCode,
                nextNodeTitle,
                step.getScoreAwarded(),
                step.getFeedbackSnapshot(),
                step.getDecisionTakenAt()
        );
    }

    private AttemptReviewResponse toReviewResponse(AttemptReview review) {
        return new AttemptReviewResponse(
                review.getId(),
                review.getAttempt().getId(),
                review.getTeacher().getId(),
                review.getTeacher().getNames() + " " + review.getTeacher().getLastNames(),
                review.getTeacher().getEmail(),
                review.getManualScore(),
                review.getComments(),
                review.getReviewedAt(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }

    private String cleanNullable(String value) {
        if (value == null) {
            return null;
        }

        String cleaned = value.trim();
        return cleaned.isEmpty() ? null : cleaned;
    }
}