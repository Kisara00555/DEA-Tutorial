package com.nsbm.service;

import com.nsbm.dto.AuthResponse;
import com.nsbm.dto.UserLoginRequest;
import com.nsbm.entity.User;
import com.nsbm.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    /**
     * Authenticate user and generate JWT token
     */
    public AuthResponse login(UserLoginRequest request) {
        // Authenticate user
        if (!userService.authenticate(request.getUsername(), request.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        // Get user details
        User user = userService.getUserByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Generate token
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName())
                .collect(Collectors.toSet());

        String token = jwtUtil.generateToken(user.getUsername(), roles);

        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .roles(roles)
                .message("Login successful")
                .build();
    }

    /**
     * Validate JWT token
     */
    public boolean validateToken(String token) {
        try {
            jwtUtil.validateToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get username from token
     */
    public String getUsernameFromToken(String token) {
        return jwtUtil.getUsernameFromToken(token);
    }

    /**
     * Get roles from token
     */
    public Set<String> getRolesFromToken(String token) {
        return jwtUtil.getRolesFromToken(token);
    }
}
