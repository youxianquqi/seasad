package com.solo.controller;

import com.solo.common.ApiResponse;
import com.solo.dto.LoginRequest;
import com.solo.dto.RegisterRequest;
import com.solo.entity.User;
import com.solo.service.UserService;
import com.solo.utils.JwtUtils;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtils jwtUtils;

    @PostMapping("/register")
    public ApiResponse<?> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        String token = jwtUtils.generateToken(user.getId().toString(), user.getRole());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", user);

        return ApiResponse.success(response, "Registration successful");
    }

    @PostMapping("/login")
    public ApiResponse<?> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.login(request);
        String token = jwtUtils.generateToken(user.getId().toString(), user.getRole());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", user);

        return ApiResponse.success(response, "Login successful");
    }

    @PostMapping("/logout")
    public ApiResponse<?> logout() {
        return ApiResponse.success(null, "Logout successful");
    }

    @PostMapping("/refresh")
    public ApiResponse<?> refreshToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ApiResponse.error(401, "Missing authorization token");
        }
        String token = authHeader.replace("Bearer ", "");
        if (!jwtUtils.isTokenValid(token)) {
            return ApiResponse.error(401, "Invalid token");
        }

        String userId = jwtUtils.getUserIdFromToken(token);
        String role = jwtUtils.getRoleFromToken(token);
        String newToken = jwtUtils.generateToken(userId, role);
        Map<String, Object> response = new HashMap<>();
        response.put("token", newToken);
        response.put("user", userService.getUserById(Long.valueOf(userId)));
        return ApiResponse.success(response);
    }
}
