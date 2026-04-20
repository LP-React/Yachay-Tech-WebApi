package com.cibertec.yachaytech.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.yachaytech.dto.SimulationRequest;
import com.cibertec.yachaytech.dto.SimulationResponse;
import com.cibertec.yachaytech.service.SimulationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/simulations")
public class SimulationController {

    private final SimulationService simulationService;

    public SimulationController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @GetMapping
    public ResponseEntity<List<SimulationResponse>> findAll() {
        return ResponseEntity.ok(simulationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SimulationResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(simulationService.findById(id));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<SimulationResponse>> findByCourseId(@PathVariable Long courseId) {
        return ResponseEntity.ok(simulationService.findByCourseId(courseId));
    }

    @PostMapping
    public ResponseEntity<SimulationResponse> create(@Valid @RequestBody SimulationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(simulationService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SimulationResponse> update(@PathVariable Long id,
                                                     @Valid @RequestBody SimulationRequest request) {
        return ResponseEntity.ok(simulationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        simulationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}