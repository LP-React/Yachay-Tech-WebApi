package com.cibertec.yachaytech.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.yachaytech.dto.CourseEnrollmentRequest;
import com.cibertec.yachaytech.dto.CourseEnrollmentResponse;
import com.cibertec.yachaytech.service.CourseEnrollmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/enrollments")
public class CourseEnrollmentController {

    private final CourseEnrollmentService courseEnrollmentService;

    public CourseEnrollmentController(CourseEnrollmentService courseEnrollmentService) {
        this.courseEnrollmentService = courseEnrollmentService;
    }

    @GetMapping
    public ResponseEntity<List<CourseEnrollmentResponse>> findAll() {
        return ResponseEntity.ok(courseEnrollmentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseEnrollmentResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(courseEnrollmentService.findById(id));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<CourseEnrollmentResponse>> findByCourseId(@PathVariable Long courseId) {
        return ResponseEntity.ok(courseEnrollmentService.findByCourseId(courseId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CourseEnrollmentResponse>> findByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(courseEnrollmentService.findByUserId(userId));
    }

    @PostMapping
    public ResponseEntity<CourseEnrollmentResponse> create(@Valid @RequestBody CourseEnrollmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseEnrollmentService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseEnrollmentResponse> update(@PathVariable Long id,
                                                           @Valid @RequestBody CourseEnrollmentRequest request) {
        return ResponseEntity.ok(courseEnrollmentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courseEnrollmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}