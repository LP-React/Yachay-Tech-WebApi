package com.cibertec.yachaytech.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.CourseRequest;
import com.cibertec.yachaytech.dto.CourseResponse;
import com.cibertec.yachaytech.entity.Course;
import com.cibertec.yachaytech.repository.CourseRepository;
import com.cibertec.yachaytech.service.CourseService;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> findAll() {
        return courseRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse findById(Long id) {
        return toResponse(getCourseById(id));
    }

    @Override
    public CourseResponse create(CourseRequest request) {
        String code = normalizeCode(request.code());

        if (courseRepository.existsByCode(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un curso con ese código");
        }

        Course course = new Course();
        course.setCode(code);
        course.setName(clean(request.name()));
        course.setDescription(cleanNullable(request.description()));
        course.setIsActive(request.isActive() != null ? request.isActive() : true);

        return toResponse(courseRepository.save(course));
    }

    @Override
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = getCourseById(id);
        String code = normalizeCode(request.code());

        courseRepository.findByCode(code).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un curso con ese código");
            }
        });

        course.setCode(code);
        course.setName(clean(request.name()));
        course.setDescription(cleanNullable(request.description()));
        course.setIsActive(request.isActive() != null ? request.isActive() : course.getIsActive());

        return toResponse(courseRepository.save(course));
    }

    @Override
    public void delete(Long id) {
        Course course = getCourseById(id);
        course.setIsActive(false);
        courseRepository.save(course);
    }

    private Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Curso no encontrado"));
    }

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCode(),
                course.getName(),
                course.getDescription(),
                course.getIsActive(),
                course.getCreatedAt(),
                course.getUpdatedAt()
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