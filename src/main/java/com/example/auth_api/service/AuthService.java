package com.example.auth_api.service;

import com.example.auth_api.dto.AuthResponse;
import com.example.auth_api.dto.LoginRequest;
import com.example.auth_api.dto.RefreshTokenRequest;
import com.example.auth_api.dto.RegisterRequest;

public interface AuthService {
    void register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(String email);
}
