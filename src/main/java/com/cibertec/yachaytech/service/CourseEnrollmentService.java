package com.cibertec.yachaytech.service;

import java.util.List;

import com.cibertec.yachaytech.dto.CourseEnrollmentRequest;
import com.cibertec.yachaytech.dto.CourseEnrollmentResponse;

public interface CourseEnrollmentService {

    List<CourseEnrollmentResponse> findAll();

    CourseEnrollmentResponse findById(Long id);

    List<CourseEnrollmentResponse> findByCourseId(Long courseId);

    List<CourseEnrollmentResponse> findByUserId(Long userId);

    CourseEnrollmentResponse create(CourseEnrollmentRequest request);

    CourseEnrollmentResponse update(Long id, CourseEnrollmentRequest request);

    void delete(Long id);
}