package com.cibertec.yachaytech.entity;

import com.cibertec.yachaytech.enums.NodeType;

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
@Table(name = "simulation_nodes")
public class SimulationNode extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "simulation_id", nullable = false)
    private Simulation simulation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phase_id")
    private SimulationPhase phase;

    @Column(name = "node_code", nullable = false, length = 50)
    private String nodeCode;

    @Column(name = "title", nullable = false, length = 180)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "node_type", nullable = false)
    private NodeType nodeType;

    @Lob
    @Column(name = "prompt_text")
    private String promptText;

    @Lob
    @Column(name = "content_text")
    private String contentText;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 1;

    @Column(name = "is_initial_node", nullable = false)
    private Boolean isInitialNode = false;

    @Column(name = "is_final_node", nullable = false)
    private Boolean isFinalNode = false;

    @Column(name = "shuffle_options", nullable = false)
    private Boolean shuffleOptions = false;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public SimulationNode() {
    }

    public Long getId() {
        return id;
    }

    public Simulation getSimulation() {
        return simulation;
    }

    public SimulationPhase getPhase() {
        return phase;
    }

    public String getNodeCode() {
        return nodeCode;
    }

    public String getTitle() {
        return title;
    }

    public NodeType getNodeType() {
        return nodeType;
    }

    public String getPromptText() {
        return promptText;
    }

    public String getContentText() {
        return contentText;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public Boolean getIsInitialNode() {
        return isInitialNode;
    }

    public Boolean getIsFinalNode() {
        return isFinalNode;
    }

    public Boolean getShuffleOptions() {
        return shuffleOptions;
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

    public void setPhase(SimulationPhase phase) {
        this.phase = phase;
    }

    public void setNodeCode(String nodeCode) {
        this.nodeCode = nodeCode;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setNodeType(NodeType nodeType) {
        this.nodeType = nodeType;
    }

    public void setPromptText(String promptText) {
        this.promptText = promptText;
    }

    public void setContentText(String contentText) {
        this.contentText = contentText;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public void setIsInitialNode(Boolean initialNode) {
        isInitialNode = initialNode;
    }

    public void setIsFinalNode(Boolean finalNode) {
        isFinalNode = finalNode;
    }

    public void setShuffleOptions(Boolean shuffleOptions) {
        this.shuffleOptions = shuffleOptions;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }
}