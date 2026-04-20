package com.cibertec.yachaytech.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.yachaytech.entity.CourseEnrollment;
import com.cibertec.yachaytech.enums.CourseRole;

public interface CourseEnrollmentRepository extends JpaRepository<CourseEnrollment, Long> {

    List<CourseEnrollment> findByCourseId(Long courseId);

    List<CourseEnrollment> findByUserId(Long userId);

    List<CourseEnrollment> findByCourseIdAndIsActiveTrue(Long courseId);

    List<CourseEnrollment> findByUserIdAndIsActiveTrue(Long userId);

    Optional<CourseEnrollment> findByCourseIdAndUserIdAndCourseRole(Long courseId, Long userId, CourseRole courseRole);
}