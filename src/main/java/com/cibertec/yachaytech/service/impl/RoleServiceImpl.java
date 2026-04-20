package com.cibertec.yachaytech.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.RoleRequest;
import com.cibertec.yachaytech.dto.RoleResponse;
import com.cibertec.yachaytech.entity.Role;
import com.cibertec.yachaytech.repository.RoleRepository;
import com.cibertec.yachaytech.service.RoleService;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    public RoleServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> findAll() {
        return roleRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse findById(Long id) {
        Role role = getRoleById(id);
        return toResponse(role);
    }

    @Override
    public RoleResponse create(RoleRequest request) {
        String code = normalizeCode(request.code());
        String name = clean(request.name());

        if (roleRepository.existsByCode(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un rol con ese código");
        }

        roleRepository.findByName(name).ifPresent(role -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un rol con ese nombre");
        });

        Role role = new Role();
        role.setCode(code);
        role.setName(name);
        role.setDescription(cleanNullable(request.description()));
        role.setIsActive(request.isActive() != null ? request.isActive() : true);

        return toResponse(roleRepository.save(role));
    }

    @Override
    public RoleResponse update(Long id, RoleRequest request) {
        Role role = getRoleById(id);

        String code = normalizeCode(request.code());
        String name = clean(request.name());

        roleRepository.findByCode(code).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un rol con ese código");
            }
        });

        roleRepository.findByName(name).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un rol con ese nombre");
            }
        });

        role.setCode(code);
        role.setName(name);
        role.setDescription(cleanNullable(request.description()));
        role.setIsActive(request.isActive() != null ? request.isActive() : role.getIsActive());

        return toResponse(roleRepository.save(role));
    }

    @Override
    public void delete(Long id) {
        Role role = getRoleById(id);

        if ("ADMINISTRADOR".equalsIgnoreCase(role.getCode())
                || "DOCENTE".equalsIgnoreCase(role.getCode())
                || "ESTUDIANTE".equalsIgnoreCase(role.getCode())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede desactivar un rol base del sistema");
        }

        role.setIsActive(false);
        roleRepository.save(role);
    }

    private Role getRoleById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Rol no encontrado"));
    }

    private RoleResponse toResponse(Role role) {
        return new RoleResponse(
                role.getId(),
                role.getCode(),
                role.getName(),
                role.getDescription(),
                role.getIsActive(),
                role.getCreatedAt(),
                role.getUpdatedAt()
        );
    }

    private String normalizeCode(String code) {
        return code == null ? null : code.trim().toUpperCase();
    }

    private String clean(String value) {
        return value == null ? null : value.trim();
    }

    private String cleanNullable(String value) {
        if (value == null) {
            return null;
        }
        String cleaned = value.trim();
        return cleaned.isEmpty() ? null : cleaned;
    }
}