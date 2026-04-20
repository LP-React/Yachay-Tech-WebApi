package com.cibertec.yachaytech.service;

import java.util.List;

import com.cibertec.yachaytech.dto.StartSimulationAttemptRequest;
import com.cibertec.yachaytech.dto.StudentAttemptResponse;
import com.cibertec.yachaytech.dto.SubmitAttemptOptionRequest;

public interface StudentSimulationFlowService {

    StudentAttemptResponse startOrResume(StartSimulationAttemptRequest request);

    StudentAttemptResponse getAttempt(Long attemptId);

    List<StudentAttemptResponse> findAttemptsByStudent(Long studentId);

    StudentAttemptResponse answer(Long attemptId, SubmitAttemptOptionRequest request);

    StudentAttemptResponse continueNode(Long attemptId);
}