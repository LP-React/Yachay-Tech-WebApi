package com.cibertec.yachaytech.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.yachaytech.dto.SimulationPhaseRequest;
import com.cibertec.yachaytech.dto.SimulationPhaseResponse;
import com.cibertec.yachaytech.service.SimulationPhaseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/simulation-phases")
public class SimulationPhaseController {

    private final SimulationPhaseService simulationPhaseService;

    public SimulationPhaseController(SimulationPhaseService simulationPhaseService) {
        this.simulationPhaseService = simulationPhaseService;
    }

    @GetMapping
    public ResponseEntity<List<SimulationPhaseResponse>> findAll() {
        return ResponseEntity.ok(simulationPhaseService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SimulationPhaseResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(simulationPhaseService.findById(id));
    }

    @GetMapping("/simulation/{simulationId}")
    public ResponseEntity<List<SimulationPhaseResponse>> findBySimulationId(@PathVariable Long simulationId) {
        return ResponseEntity.ok(simulationPhaseService.findBySimulationId(simulationId));
    }

    @PostMapping
    public ResponseEntity<SimulationPhaseResponse> create(@Valid @RequestBody SimulationPhaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(simulationPhaseService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SimulationPhaseResponse> update(@PathVariable Long id,
                                                          @Valid @RequestBody SimulationPhaseRequest request) {
        return ResponseEntity.ok(simulationPhaseService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        simulationPhaseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}