package com.cibertec.yachaytech.service;

import com.cibertec.yachaytech.dto.LoginRequest;
import com.cibertec.yachaytech.dto.LoginResponse;
import com.cibertec.yachaytech.dto.RegisterRequest;
import com.cibertec.yachaytech.dto.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
}