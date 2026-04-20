package com.cibertec.yachaytech.service;

import java.util.List;

import com.cibertec.yachaytech.dto.AttemptReviewRequest;
import com.cibertec.yachaytech.dto.AttemptReviewResponse;
import com.cibertec.yachaytech.dto.AttemptStepTraceResponse;
import com.cibertec.yachaytech.dto.TeacherAttemptDetailResponse;
import com.cibertec.yachaytech.dto.TeacherAttemptSummaryResponse;

public interface TeacherConsultationService {

    List<TeacherAttemptSummaryResponse> findAttemptsByCourse(Long teacherId, Long courseId);

    List<TeacherAttemptSummaryResponse> findAttemptsBySimulation(Long teacherId, Long simulationId);

    TeacherAttemptDetailResponse getAttemptDetail(Long teacherId, Long attemptId);

    List<AttemptStepTraceResponse> getAttemptTrace(Long teacherId, Long attemptId);

    List<AttemptReviewResponse> getAttemptReviews(Long teacherId, Long attemptId);

    List<AttemptReviewResponse> findReviewsByTeacher(Long teacherId);

    AttemptReviewResponse saveReview(AttemptReviewRequest request);
}