package com.example.auth_api.service;

//#region Imports
import java.time.Instant;
import java.util.Set;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.auth_api.dto.AuthResponse;
import com.example.auth_api.dto.LoginRequest;
import com.example.auth_api.dto.RegisterRequest;
import com.example.auth_api.entity.RefreshToken;
import com.example.auth_api.entity.Role;
import com.example.auth_api.entity.User;
import com.example.auth_api.entity.enums.RoleType;
import com.example.auth_api.repository.RefreshTokenRepository;
import com.example.auth_api.repository.RoleRepository;
import com.example.auth_api.repository.UserRepository;
import com.example.auth_api.security.jwt.JwtProperties;
import com.example.auth_api.security.jwt.JwtUtil;

import lombok.RequiredArgsConstructor;
//#endregion

//#region Class Definition
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Email already exists");
        }

        Role userRole = roleRepository.findByName(RoleType.USER)
                .orElseThrow(() -> new RuntimeException("ROLE_USER not found"));

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Set.of(userRole));

        userRepository.save(user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()));
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshTokenValue = jwtUtil.generateRefreshToken(user);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(refreshTokenValue);
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(
                Instant.now().plusMillis(jwtProperties.getRefreshTokenExpiration()));
        refreshTokenRepository.deleteByUser(user);
        refreshTokenRepository.save(refreshToken);
        return new AuthResponse(accessToken, refreshTokenValue);
    }

    @Override
    public AuthResponse refreshToken(com.example.auth_api.dto.RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));
        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new RuntimeException("Refresh token has expired");
        }
        User user = refreshToken.getUser();
        String newAccessToken = jwtUtil.generateAccessToken(user);

        return new AuthResponse(newAccessToken, refreshToken.getToken());

    }

    @Override
    public void logout(String email) {
        User user = userRepository.findByUsername(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        refreshTokenRepository.deleteByUser(user);
    }

}
// #endregion