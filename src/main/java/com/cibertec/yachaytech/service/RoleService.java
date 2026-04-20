package com.cibertec.yachaytech.service;

import java.util.List;

import com.cibertec.yachaytech.dto.RoleRequest;
import com.cibertec.yachaytech.dto.RoleResponse;

public interface RoleService {
    List<RoleResponse> findAll();
    RoleResponse findById(Long id);
    RoleResponse create(RoleRequest request);
    RoleResponse update(Long id, RoleRequest request);
    void delete(Long id);
}