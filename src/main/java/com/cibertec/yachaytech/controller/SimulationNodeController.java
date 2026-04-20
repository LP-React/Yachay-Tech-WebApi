package com.cibertec.yachaytech.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.yachaytech.dto.SimulationNodeRequest;
import com.cibertec.yachaytech.dto.SimulationNodeResponse;
import com.cibertec.yachaytech.service.SimulationNodeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/simulation-nodes")
public class SimulationNodeController {

    private final SimulationNodeService simulationNodeService;

    public SimulationNodeController(SimulationNodeService simulationNodeService) {
        this.simulationNodeService = simulationNodeService;
    }

    @GetMapping
    public ResponseEntity<List<SimulationNodeResponse>> findAll() {
        return ResponseEntity.ok(simulationNodeService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SimulationNodeResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(simulationNodeService.findById(id));
    }

    @GetMapping("/simulation/{simulationId}")
    public ResponseEntity<List<SimulationNodeResponse>> findBySimulationId(@PathVariable Long simulationId) {
        return ResponseEntity.ok(simulationNodeService.findBySimulationId(simulationId));
    }

    @PostMapping
    public ResponseEntity<SimulationNodeResponse> create(@Valid @RequestBody SimulationNodeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(simulationNodeService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SimulationNodeResponse> update(@PathVariable Long id,
                                                         @Valid @RequestBody SimulationNodeRequest request) {
        return ResponseEntity.ok(simulationNodeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        simulationNodeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}