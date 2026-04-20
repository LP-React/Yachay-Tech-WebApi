package com.cibertec.yachaytech.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.yachaytech.dto.AttemptReviewRequest;
import com.cibertec.yachaytech.dto.AttemptReviewResponse;
import com.cibertec.yachaytech.dto.AttemptStepTraceResponse;
import com.cibertec.yachaytech.dto.TeacherAttemptDetailResponse;
import com.cibertec.yachaytech.dto.TeacherAttemptSummaryResponse;
import com.cibertec.yachaytech.service.TeacherConsultationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/teacher-consultation")
public class TeacherConsultationController {

    private final TeacherConsultationService teacherConsultationService;

    public TeacherConsultationController(TeacherConsultationService teacherConsultationService) {
        this.teacherConsultationService = teacherConsultationService;
    }

    @GetMapping("/courses/{courseId}/attempts")
    public ResponseEntity<List<TeacherAttemptSummaryResponse>> findAttemptsByCourse(
            @PathVariable Long courseId,
            @RequestParam Long teacherId) {
        return ResponseEntity.ok(teacherConsultationService.findAttemptsByCourse(teacherId, courseId));
    }

    @GetMapping("/simulations/{simulationId}/attempts")
    public ResponseEntity<List<TeacherAttemptSummaryResponse>> findAttemptsBySimulation(
            @PathVariable Long simulationId,
            @RequestParam Long teacherId) {
        return ResponseEntity.ok(teacherConsultationService.findAttemptsBySimulation(teacherId, simulationId));
    }

    @GetMapping("/attempts/{attemptId}")
    public ResponseEntity<TeacherAttemptDetailResponse> getAttemptDetail(
            @PathVariable Long attemptId,
            @RequestParam Long teacherId) {
        return ResponseEntity.ok(teacherConsultationService.getAttemptDetail(teacherId, attemptId));
    }

    @GetMapping("/attempts/{attemptId}/trace")
    public ResponseEntity<List<AttemptStepTraceResponse>> getAttemptTrace(
            @PathVariable Long attemptId,
            @RequestParam Long teacherId) {
        return ResponseEntity.ok(teacherConsultationService.getAttemptTrace(teacherId, attemptId));
    }

    @GetMapping("/attempts/{attemptId}/reviews")
    public ResponseEntity<List<AttemptReviewResponse>> getAttemptReviews(
            @PathVariable Long attemptId,
            @RequestParam Long teacherId) {
        return ResponseEntity.ok(teacherConsultationService.getAttemptReviews(teacherId, attemptId));
    }

    @GetMapping("/teachers/{teacherId}/reviews")
    public ResponseEntity<List<AttemptReviewResponse>> findReviewsByTeacher(@PathVariable Long teacherId) {
        return ResponseEntity.ok(teacherConsultationService.findReviewsByTeacher(teacherId));
    }

    @PostMapping("/reviews")
    public ResponseEntity<AttemptReviewResponse> saveReview(@Valid @RequestBody AttemptReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(teacherConsultationService.saveReview(request));
    }
}