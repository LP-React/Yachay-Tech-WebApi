package com.cibertec.yachaytech.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.yachaytech.dto.SimulationResultLevelRequest;
import com.cibertec.yachaytech.dto.SimulationResultLevelResponse;
import com.cibertec.yachaytech.service.SimulationResultLevelService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/simulation-result-levels")
public class SimulationResultLevelController {

    private final SimulationResultLevelService simulationResultLevelService;

    public SimulationResultLevelController(SimulationResultLevelService simulationResultLevelService) {
        this.simulationResultLevelService = simulationResultLevelService;
    }

    @GetMapping
    public ResponseEntity<List<SimulationResultLevelResponse>> findAll() {
        return ResponseEntity.ok(simulationResultLevelService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SimulationResultLevelResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(simulationResultLevelService.findById(id));
    }

    @GetMapping("/simulation/{simulationId}")
    public ResponseEntity<List<SimulationResultLevelResponse>> findBySimulationId(@PathVariable Long simulationId) {
        return ResponseEntity.ok(simulationResultLevelService.findBySimulationId(simulationId));
    }

    @PostMapping
    public ResponseEntity<SimulationResultLevelResponse> create(
            @Valid @RequestBody SimulationResultLevelRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(simulationResultLevelService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SimulationResultLevelResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SimulationResultLevelRequest request) {
        return ResponseEntity.ok(simulationResultLevelService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        simulationResultLevelService.delete(id);
        return ResponseEntity.noContent().build();
    }
}