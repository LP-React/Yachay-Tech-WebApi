package com.cibertec.yachaytech.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.yachaytech.dto.StartSimulationAttemptRequest;
import com.cibertec.yachaytech.dto.StudentAttemptResponse;
import com.cibertec.yachaytech.dto.SubmitAttemptOptionRequest;
import com.cibertec.yachaytech.service.StudentSimulationFlowService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/student-simulation-flow")
public class StudentSimulationFlowController {

    private final StudentSimulationFlowService studentSimulationFlowService;

    public StudentSimulationFlowController(StudentSimulationFlowService studentSimulationFlowService) {
        this.studentSimulationFlowService = studentSimulationFlowService;
    }

    @PostMapping("/start")
    public ResponseEntity<StudentAttemptResponse> startOrResume(
            @Valid @RequestBody StartSimulationAttemptRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentSimulationFlowService.startOrResume(request));
    }

    @GetMapping("/attempts/{attemptId}")
    public ResponseEntity<StudentAttemptResponse> getAttempt(@PathVariable Long attemptId) {
        return ResponseEntity.ok(studentSimulationFlowService.getAttempt(attemptId));
    }

    @GetMapping("/students/{studentId}/attempts")
    public ResponseEntity<List<StudentAttemptResponse>> findAttemptsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(studentSimulationFlowService.findAttemptsByStudent(studentId));
    }

    @PostMapping("/attempts/{attemptId}/answer")
    public ResponseEntity<StudentAttemptResponse> answer(
            @PathVariable Long attemptId,
            @Valid @RequestBody SubmitAttemptOptionRequest request) {
        return ResponseEntity.ok(studentSimulationFlowService.answer(attemptId, request));
    }

    @PostMapping("/attempts/{attemptId}/continue")
    public ResponseEntity<StudentAttemptResponse> continueNode(@PathVariable Long attemptId) {
        return ResponseEntity.ok(studentSimulationFlowService.continueNode(attemptId));
    }
}