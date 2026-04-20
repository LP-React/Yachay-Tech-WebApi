package com.cibertec.yachaytech.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.yachaytech.dto.NodeOptionRequest;
import com.cibertec.yachaytech.dto.NodeOptionResponse;
import com.cibertec.yachaytech.service.NodeOptionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/node-options")
public class NodeOptionController {

    private final NodeOptionService nodeOptionService;

    public NodeOptionController(NodeOptionService nodeOptionService) {
        this.nodeOptionService = nodeOptionService;
    }

    @GetMapping
    public ResponseEntity<List<NodeOptionResponse>> findAll() {
        return ResponseEntity.ok(nodeOptionService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NodeOptionResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(nodeOptionService.findById(id));
    }

    @GetMapping("/node/{nodeId}")
    public ResponseEntity<List<NodeOptionResponse>> findByNodeId(@PathVariable Long nodeId) {
        return ResponseEntity.ok(nodeOptionService.findByNodeId(nodeId));
    }

    @PostMapping
    public ResponseEntity<NodeOptionResponse> create(@Valid @RequestBody NodeOptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(nodeOptionService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NodeOptionResponse> update(@PathVariable Long id,
                                                     @Valid @RequestBody NodeOptionRequest request) {
        return ResponseEntity.ok(nodeOptionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        nodeOptionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}