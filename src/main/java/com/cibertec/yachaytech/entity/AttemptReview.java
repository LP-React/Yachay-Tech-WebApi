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
@Table(name = "attempt_reviews")
public class AttemptReview extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private SimulationAttempt attempt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private User teacher;

    @Column(name = "manual_score", precision = 6, scale = 2)
    private BigDecimal manualScore;

    @Lob
    @Column(name = "comments")
    private String comments;

    @Column(name = "reviewed_at", insertable = false, updatable = false)
    private LocalDateTime reviewedAt;

    public AttemptReview() {
    }

    public Long getId() {
        return id;
    }

    public SimulationAttempt getAttempt() {
        return attempt;
    }

    public User getTeacher() {
        return teacher;
    }

    public BigDecimal getManualScore() {
        return manualScore;
    }

    public String getComments() {
        return comments;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setAttempt(SimulationAttempt attempt) {
        this.attempt = attempt;
    }

    public void setTeacher(User teacher) {
        this.teacher = teacher;
    }

    public void setManualScore(BigDecimal manualScore) {
        this.manualScore = manualScore;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}