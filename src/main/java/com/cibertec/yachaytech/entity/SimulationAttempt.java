package com.cibertec.yachaytech.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.cibertec.yachaytech.enums.AttemptStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "simulation_attempts")
public class SimulationAttempt extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "simulation_id", nullable = false)
    private Simulation simulation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AttemptStatus status = AttemptStatus.IN_PROGRESS;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_node_id")
    private SimulationNode currentNode;

    @Column(name = "total_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal totalScore = BigDecimal.ZERO;

    @Column(name = "started_at", insertable = false, updatable = false)
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "final_result_level_id")
    private SimulationResultLevel finalResultLevel;

    @Lob
    @Column(name = "final_feedback_text")
    private String finalFeedbackText;

    @Lob
    @Column(name = "company_response_text")
    private String companyResponseText;

    public SimulationAttempt() {
    }

    public Long getId() {
        return id;
    }

    public Simulation getSimulation() {
        return simulation;
    }

    public User getStudent() {
        return student;
    }

    public AttemptStatus getStatus() {
        return status;
    }

    public SimulationNode getCurrentNode() {
        return currentNode;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public SimulationResultLevel getFinalResultLevel() {
        return finalResultLevel;
    }

    public String getFinalFeedbackText() {
        return finalFeedbackText;
    }

    public String getCompanyResponseText() {
        return companyResponseText;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setSimulation(Simulation simulation) {
        this.simulation = simulation;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public void setStatus(AttemptStatus status) {
        this.status = status;
    }

    public void setCurrentNode(SimulationNode currentNode) {
        this.currentNode = currentNode;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public void setFinalResultLevel(SimulationResultLevel finalResultLevel) {
        this.finalResultLevel = finalResultLevel;
    }

    public void setFinalFeedbackText(String finalFeedbackText) {
        this.finalFeedbackText = finalFeedbackText;
    }

    public void setCompanyResponseText(String companyResponseText) {
        this.companyResponseText = companyResponseText;
    }
}