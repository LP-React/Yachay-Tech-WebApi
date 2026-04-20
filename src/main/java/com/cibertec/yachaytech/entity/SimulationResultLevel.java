package com.cibertec.yachaytech.entity;

import java.math.BigDecimal;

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
@Table(name = "simulation_result_levels")
public class SimulationResultLevel extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "simulation_id", nullable = false)
    private Simulation simulation;

    @Column(name = "level_code", nullable = false, length = 30)
    private String levelCode;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "min_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal minScore;

    @Column(name = "max_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal maxScore;

    @Lob
    @Column(name = "positive_feedback_text")
    private String positiveFeedbackText;

    @Lob
    @Column(name = "company_response_text")
    private String companyResponseText;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 1;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public SimulationResultLevel() {
    }

    public Long getId() {
        return id;
    }

    public Simulation getSimulation() {
        return simulation;
    }

    public String getLevelCode() {
        return levelCode;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getMinScore() {
        return minScore;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public String getPositiveFeedbackText() {
        return positiveFeedbackText;
    }

    public String getCompanyResponseText() {
        return companyResponseText;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setSimulation(Simulation simulation) {
        this.simulation = simulation;
    }

    public void setLevelCode(String levelCode) {
        this.levelCode = levelCode;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setMinScore(BigDecimal minScore) {
        this.minScore = minScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public void setPositiveFeedbackText(String positiveFeedbackText) {
        this.positiveFeedbackText = positiveFeedbackText;
    }

    public void setCompanyResponseText(String companyResponseText) {
        this.companyResponseText = companyResponseText;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }
}