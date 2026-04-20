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
@Table(name = "node_options")
public class NodeOption extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "node_id", nullable = false)
    private SimulationNode node;

    @Column(name = "option_code", nullable = false, length = 50)
    private String optionCode;

    @Column(name = "option_text", nullable = false, length = 255)
    private String optionText;

    @Lob
    @Column(name = "option_description")
    private String optionDescription;

    @Lob
    @Column(name = "feedback_text")
    private String feedbackText;

    @Column(name = "score_value", nullable = false, precision = 6, scale = 2)
    private BigDecimal scoreValue = BigDecimal.ZERO;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "next_node_id")
    private SimulationNode nextNode;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public NodeOption() {
    }

    public Long getId() {
        return id;
    }

    public SimulationNode getNode() {
        return node;
    }

    public String getOptionCode() {
        return optionCode;
    }

    public String getOptionText() {
        return optionText;
    }

    public String getOptionDescription() {
        return optionDescription;
    }

    public String getFeedbackText() {
        return feedbackText;
    }

    public BigDecimal getScoreValue() {
        return scoreValue;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public SimulationNode getNextNode() {
        return nextNode;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNode(SimulationNode node) {
        this.node = node;
    }

    public void setOptionCode(String optionCode) {
        this.optionCode = optionCode;
    }

    public void setOptionText(String optionText) {
        this.optionText = optionText;
    }

    public void setOptionDescription(String optionDescription) {
        this.optionDescription = optionDescription;
    }

    public void setFeedbackText(String feedbackText) {
        this.feedbackText = feedbackText;
    }

    public void setScoreValue(BigDecimal scoreValue) {
        this.scoreValue = scoreValue;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public void setNextNode(SimulationNode nextNode) {
        this.nextNode = nextNode;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }
}