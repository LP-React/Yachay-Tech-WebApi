package com.cibertec.yachaytech.service.impl;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cibertec.yachaytech.dto.LoginRequest;
import com.cibertec.yachaytech.dto.LoginResponse;
import com.cibertec.yachaytech.dto.RegisterRequest;
import com.cibertec.yachaytech.dto.UserResponse;
import com.cibertec.yachaytech.entity.Role;
import com.cibertec.yachaytech.entity.User;
import com.cibertec.yachaytech.repository.RoleRepository;
import com.cibertec.yachaytech.repository.UserRepository;
import com.cibertec.yachaytech.service.AuthService;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        Role studentRole = roleRepository.findByCode("ESTUDIANTE")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el rol ESTUDIANTE"));

        validateStudentEmail(studentRole, normalizedEmail);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        User user = new User();
        user.setRole(studentRole);
        user.setNames(clean(request.names()));
        user.setLastNames(clean(request.lastNames()));
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setInstitutionalCode(cleanNullable(request.institutionalCode()));
        user.setPhone(cleanNullable(request.phone()));
        user.setIsActive(true);

        User savedUser = userRepository.save(user);
        return toUserResponse(savedUser);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Correo incorrecto"));

        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "El usuario está inactivo");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Contraseña incorrecta");
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        return new LoginResponse(
                user.getId(),
                user.getNames() + " " + user.getLastNames(),
                user.getEmail(),
                user.getRole().getCode(),
                user.getRole().getName(),
                user.getIsActive(),
                user.getLastLoginAt(),
                "Login correcto"
        );
    }

    private void validateStudentEmail(Role role, String email) {
        if ("ESTUDIANTE".equalsIgnoreCase(role.getCode())
                && !email.endsWith("@cibertec.edu.pe")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estudiante debe registrarse con correo institucional @cibertec.edu.pe");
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
        String cleanedValue = value.trim();
        return cleanedValue.isEmpty() ? null : cleanedValue;
    }

    private UserResponse toUserResponse(User user) {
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