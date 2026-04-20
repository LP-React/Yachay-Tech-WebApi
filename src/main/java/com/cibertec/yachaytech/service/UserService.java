package com.cibertec.yachaytech.service;

import java.util.List;

import com.cibertec.yachaytech.dto.UserCreateRequest;
import com.cibertec.yachaytech.dto.UserResponse;
import com.cibertec.yachaytech.dto.UserUpdateRequest;

public interface UserService {
    List<UserResponse> findAll();
    UserResponse findById(Long id);
    UserResponse create(UserCreateRequest request);
    UserResponse update(Long id, UserUpdateRequest request);
    void delete(Long id);
}