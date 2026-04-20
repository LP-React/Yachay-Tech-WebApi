package com.cibertec.yachaytech.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.yachaytech.entity.AttemptReview;

public interface AttemptReviewRepository extends JpaRepository<AttemptReview, Long> {

    List<AttemptReview> findByTeacherId(Long teacherId);

    List<AttemptReview> findByAttemptId(Long attemptId);

    List<AttemptReview> findByTeacherIdOrderByReviewedAtDesc(Long teacherId);

    List<AttemptReview> findByAttemptIdOrderByReviewedAtDesc(Long attemptId);

    Optional<AttemptReview> findByAttemptIdAndTeacherId(Long attemptId, Long teacherId);
}