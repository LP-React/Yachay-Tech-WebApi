package com.cibertec.yachaytech.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.CourseEnrollmentRequest;
import com.cibertec.yachaytech.dto.CourseEnrollmentResponse;
import com.cibertec.yachaytech.entity.Course;
import com.cibertec.yachaytech.entity.CourseEnrollment;
import com.cibertec.yachaytech.entity.User;
import com.cibertec.yachaytech.enums.CourseRole;
import com.cibertec.yachaytech.repository.CourseEnrollmentRepository;
import com.cibertec.yachaytech.repository.CourseRepository;
import com.cibertec.yachaytech.repository.UserRepository;
import com.cibertec.yachaytech.service.CourseEnrollmentService;

@Service
@Transactional
public class CourseEnrollmentServiceImpl implements CourseEnrollmentService {

    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseEnrollmentServiceImpl(CourseEnrollmentRepository courseEnrollmentRepository,
                                       CourseRepository courseRepository,
                                       UserRepository userRepository) {
        this.courseEnrollmentRepository = courseEnrollmentRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseEnrollmentResponse> findAll() {
        return courseEnrollmentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CourseEnrollmentResponse findById(Long id) {
        return toResponse(getEnrollmentById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseEnrollmentResponse> findByCourseId(Long courseId) {
        validateCourseExists(courseId);

        return courseEnrollmentRepository.findByCourseId(courseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseEnrollmentResponse> findByUserId(Long userId) {
        validateUserExists(userId);

        return courseEnrollmentRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CourseEnrollmentResponse create(CourseEnrollmentRequest request) {
        Course course = getCourseById(request.courseId());
        User user = getUserById(request.userId());
        CourseRole courseRole = request.courseRole();

        validateCourseAndUserAreActive(course, user);
        validateBusinessRule(user, courseRole);

        CourseEnrollment existing = courseEnrollmentRepository
                .findByCourseIdAndUserIdAndCourseRole(course.getId(), user.getId(), courseRole)
                .orElse(null);

        if (existing != null) {
            if (Boolean.TRUE.equals(existing.getIsActive())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El usuario ya está matriculado en este curso con ese rol");
            }

            existing.setIsActive(true);
            return toResponse(courseEnrollmentRepository.save(existing));
        }

        CourseEnrollment enrollment = new CourseEnrollment();
        enrollment.setCourse(course);
        enrollment.setUser(user);
        enrollment.setCourseRole(courseRole);
        enrollment.setIsActive(request.isActive() != null ? request.isActive() : true);

        return toResponse(courseEnrollmentRepository.save(enrollment));
    }

    @Override
    public CourseEnrollmentResponse update(Long id, CourseEnrollmentRequest request) {
        CourseEnrollment enrollment = getEnrollmentById(id);
        Course course = getCourseById(request.courseId());
        User user = getUserById(request.userId());
        CourseRole courseRole = request.courseRole();

        validateCourseAndUserAreActive(course, user);
        validateBusinessRule(user, courseRole);

        CourseEnrollment existing = courseEnrollmentRepository
                .findByCourseIdAndUserIdAndCourseRole(course.getId(), user.getId(), courseRole)
                .orElse(null);

        if (existing != null && !existing.getId().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una matrícula con ese curso, usuario y rol");
        }

        enrollment.setCourse(course);
        enrollment.setUser(user);
        enrollment.setCourseRole(courseRole);

        if (request.isActive() != null) {
            enrollment.setIsActive(request.isActive());
        }

        return toResponse(courseEnrollmentRepository.save(enrollment));
    }

    @Override
    public void delete(Long id) {
        CourseEnrollment enrollment = getEnrollmentById(id);
        enrollment.setIsActive(false);
        courseEnrollmentRepository.save(enrollment);
    }

    private CourseEnrollment getEnrollmentById(Long id) {
        return courseEnrollmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Matrícula no encontrada"));
    }

    private Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Curso no encontrado"));
    }

    private User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private void validateCourseExists(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso no encontrado");
        }
    }

    private void validateUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
    }

    private void validateCourseAndUserAreActive(Course course, User user) {
        if (Boolean.FALSE.equals(course.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "No se puede usar un curso inactivo");
        }

        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "No se puede usar un usuario inactivo");
        }
    }

    private void validateBusinessRule(User user, CourseRole courseRole) {
        String systemRoleCode = user.getRole().getCode();

        if (courseRole == CourseRole.DOCENTE && !"DOCENTE".equalsIgnoreCase(systemRoleCode)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo un usuario con rol del sistema DOCENTE puede matricularse como DOCENTE");
        }

        if (courseRole == CourseRole.ESTUDIANTE && !"ESTUDIANTE".equalsIgnoreCase(systemRoleCode)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo un usuario con rol del sistema ESTUDIANTE puede matricularse como ESTUDIANTE");
        }
    }

    private CourseEnrollmentResponse toResponse(CourseEnrollment enrollment) {
        User user = enrollment.getUser();

        return new CourseEnrollmentResponse(
                enrollment.getId(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getCode(),
                enrollment.getCourse().getName(),
                user.getId(),
                user.getNames() + " " + user.getLastNames(),
                user.getEmail(),
                user.getRole().getId(),
                user.getRole().getCode(),
                user.getRole().getName(),
                enrollment.getCourseRole(),
                enrollment.getIsActive(),
                enrollment.getEnrolledAt(),
                enrollment.getCreatedAt(),
                enrollment.getUpdatedAt()
        );
    }
}