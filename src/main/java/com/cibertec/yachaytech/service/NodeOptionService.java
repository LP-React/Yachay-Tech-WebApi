package com.cibertec.yachaytech.service;

import java.util.List;

import com.cibertec.yachaytech.dto.NodeOptionRequest;
import com.cibertec.yachaytech.dto.NodeOptionResponse;

public interface NodeOptionService {

    List<NodeOptionResponse> findAll();

    NodeOptionResponse findById(Long id);

    List<NodeOptionResponse> findByNodeId(Long nodeId);

    NodeOptionResponse create(NodeOptionRequest request);

    NodeOptionResponse update(Long id, NodeOptionRequest request);

    void delete(Long id);
}