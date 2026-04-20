package com.cibertec.yachaytech.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.SimulationRequest;
import com.cibertec.yachaytech.dto.SimulationResponse;
import com.cibertec.yachaytech.entity.Course;
import com.cibertec.yachaytech.entity.Simulation;
import com.cibertec.yachaytech.repository.CourseRepository;
import com.cibertec.yachaytech.repository.SimulationRepository;
import com.cibertec.yachaytech.service.SimulationService;

@Service
@Transactional
public class SimulationServiceImpl implements SimulationService {

    private final SimulationRepository simulationRepository;
    private final CourseRepository courseRepository;

    public SimulationServiceImpl(SimulationRepository simulationRepository,
                                 CourseRepository courseRepository) {
        this.simulationRepository = simulationRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationResponse> findAll() {
        return simulationRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SimulationResponse findById(Long id) {
        return toResponse(getSimulationById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationResponse> findByCourseId(Long courseId) {
        validateCourseExists(courseId);

        return simulationRepository.findByCourseId(courseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public SimulationResponse create(SimulationRequest request) {
        Course course = getCourseById(request.courseId());

        validateCourseIsActive(course);

        String code = normalizeCode(request.code());

        if (simulationRepository.existsByCode(code)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una simulación con ese código");
        }

        Simulation simulation = new Simulation();
        simulation.setCourse(course);
        simulation.setCode(code);
        simulation.setTitle(clean(request.title()));
        simulation.setDescription(cleanNullable(request.description()));
        simulation.setVersion(cleanVersion(request.version()));
        simulation.setIsActive(request.isActive() != null ? request.isActive() : true);

        return toResponse(simulationRepository.save(simulation));
    }

    @Override
    public SimulationResponse update(Long id, SimulationRequest request) {
        Simulation simulation = getSimulationById(id);
        Course course = getCourseById(request.courseId());

        validateCourseIsActive(course);

        String code = normalizeCode(request.code());

        simulationRepository.findByCode(code).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Ya existe una simulación con ese código");
            }
        });

        simulation.setCourse(course);
        simulation.setCode(code);
        simulation.setTitle(clean(request.title()));
        simulation.setDescription(cleanNullable(request.description()));
        simulation.setVersion(cleanVersion(request.version()));

        if (request.isActive() != null) {
            simulation.setIsActive(request.isActive());
        }

        return toResponse(simulationRepository.save(simulation));
    }

    @Override
    public void delete(Long id) {
        Simulation simulation = getSimulationById(id);
        simulation.setIsActive(false);
        simulationRepository.save(simulation);
    }

    private Simulation getSimulationById(Long id) {
        return simulationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Simulación no encontrada"));
    }

    private Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Curso no encontrado"));
    }

    private void validateCourseExists(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Curso no encontrado");
        }
    }

    private void validateCourseIsActive(Course course) {
        if (Boolean.FALSE.equals(course.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede usar un curso inactivo");
        }
    }

    private SimulationResponse toResponse(Simulation simulation) {
        return new SimulationResponse(
                simulation.getId(),
                simulation.getCourse().getId(),
                simulation.getCourse().getCode(),
                simulation.getCourse().getName(),
                simulation.getCode(),
                simulation.getTitle(),
                simulation.getDescription(),
                simulation.getVersion(),
                simulation.getIsActive(),
                simulation.getCreatedAt(),
                simulation.getUpdatedAt()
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

    private String cleanVersion(String version) {
        if (version == null || version.trim().isEmpty()) {
            return "1.0";
        }
        return version.trim();
    }
}