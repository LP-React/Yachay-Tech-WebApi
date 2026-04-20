package com.cibertec.yachaytech.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "attempt_steps")
public class AttemptStep extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private SimulationAttempt attempt;

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phase_id_snapshot")
    private SimulationPhase phaseSnapshot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "node_id", nullable = false)
    private SimulationNode node;

    @Column(name = "node_title_snapshot", length = 180)
    private String nodeTitleSnapshot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_id")
    private NodeOption option;

    @Column(name = "option_text_snapshot", length = 255)
    private String optionTextSnapshot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "next_node_id_snapshot")
    private SimulationNode nextNodeSnapshot;

    @Lob
    @Column(name = "feedback_snapshot")
    private String feedbackSnapshot;

    @Column(name = "score_awarded", nullable = false, precision = 6, scale = 2)
    private BigDecimal scoreAwarded = BigDecimal.ZERO;

    @Column(name = "decision_taken_at", insertable = false, updatable = false)
    private LocalDateTime decisionTakenAt;

    public AttemptStep() {
    }

    public Long getId() {
        return id;
    }

    public SimulationAttempt getAttempt() {
        return attempt;
    }

    public Integer getStepNumber() {
        return stepNumber;
    }

    public SimulationPhase getPhaseSnapshot() {
        return phaseSnapshot;
    }

    public SimulationNode getNode() {
        return node;
    }

    public String getNodeTitleSnapshot() {
        return nodeTitleSnapshot;
    }

    public NodeOption getOption() {
        return option;
    }

    public String getOptionTextSnapshot() {
        return optionTextSnapshot;
    }

    public SimulationNode getNextNodeSnapshot() {
        return nextNodeSnapshot;
    }

    public String getFeedbackSnapshot() {
        return feedbackSnapshot;
    }

    public BigDecimal getScoreAwarded() {
        return scoreAwarded;
    }

    public LocalDateTime getDecisionTakenAt() {
        return decisionTakenAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setAttempt(SimulationAttempt attempt) {
        this.attempt = attempt;
    }

    public void setStepNumber(Integer stepNumber) {
        this.stepNumber = stepNumber;
    }

    public void setPhaseSnapshot(SimulationPhase phaseSnapshot) {
        this.phaseSnapshot = phaseSnapshot;
    }

    public void setNode(SimulationNode node) {
        this.node = node;
    }

    public void setNodeTitleSnapshot(String nodeTitleSnapshot) {
        this.nodeTitleSnapshot = nodeTitleSnapshot;
    }

    public void setOption(NodeOption option) {
        this.option = option;
    }

    public void setOptionTextSnapshot(String optionTextSnapshot) {
        this.optionTextSnapshot = optionTextSnapshot;
    }

    public void setNextNodeSnapshot(SimulationNode nextNodeSnapshot) {
        this.nextNodeSnapshot = nextNodeSnapshot;
    }

    public void setFeedbackSnapshot(String feedbackSnapshot) {
        this.feedbackSnapshot = feedbackSnapshot;
    }

    public void setScoreAwarded(BigDecimal scoreAwarded) {
        this.scoreAwarded = scoreAwarded;
    }

    public void setDecisionTakenAt(LocalDateTime decisionTakenAt) {
        this.decisionTakenAt = decisionTakenAt;
    }
}