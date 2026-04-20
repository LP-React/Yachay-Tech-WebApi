package com.cibertec.yachaytech.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.UserCreateRequest;
import com.cibertec.yachaytech.dto.UserResponse;
import com.cibertec.yachaytech.dto.UserUpdateRequest;
import com.cibertec.yachaytech.entity.Role;
import com.cibertec.yachaytech.entity.User;
import com.cibertec.yachaytech.repository.RoleRepository;
import com.cibertec.yachaytech.repository.UserRepository;
import com.cibertec.yachaytech.service.UserService;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return toResponse(getUserById(id));
    }

    @Override
    public UserResponse create(UserCreateRequest request) {
        Role role = getRoleById(request.roleId());
        String email = normalizeEmail(request.email());

        validateStudentEmail(role, email);

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        User user = new User();
        user.setRole(role);
        user.setNames(clean(request.names()));
        user.setLastNames(clean(request.lastNames()));
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setInstitutionalCode(cleanNullable(request.institutionalCode()));
        user.setPhone(cleanNullable(request.phone()));
        user.setIsActive(request.isActive() != null ? request.isActive() : true);

        return toResponse(userRepository.save(user));
    }

    @Override
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = getUserById(id);
        Role role = getRoleById(request.roleId());
        String email = normalizeEmail(request.email());

        userRepository.findByEmail(email).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
            }
        });

        validateStudentEmail(role, email);

        user.setRole(role);
        user.setNames(clean(request.names()));
        user.setLastNames(clean(request.lastNames()));
        user.setEmail(email);
        user.setInstitutionalCode(cleanNullable(request.institutionalCode()));
        user.setPhone(cleanNullable(request.phone()));

        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }

        if (request.isActive() != null) {
            user.setIsActive(request.isActive());
        }

        return toResponse(userRepository.save(user));
    }

    @Override
    public void delete(Long id) {
        User user = getUserById(id);
        user.setIsActive(false);
        userRepository.save(user);
    }

    private User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Role getRoleById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Rol no encontrado"));
    }

    private void validateStudentEmail(Role role, String email) {
        if ("ESTUDIANTE".equalsIgnoreCase(role.getCode())
                && !email.endsWith("@cibertec.edu.pe")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estudiante debe usar correo institucional @cibertec.edu.pe");
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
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

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getRole().getId(),
                user.getRole().getCode(),
                user.getRole().getName(),
                user.getNames(),
                user.getLastNames(),
                user.getEmail(),
                user.getInstitutionalCode(),
                user.getPhone(),
                user.getIsActive(),
                user.getLastLoginAt(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}