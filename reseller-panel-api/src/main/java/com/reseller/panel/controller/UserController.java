package com.reseller.panel.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.reseller.panel.config.JwtUtils;
import com.reseller.panel.dto.*;
import com.reseller.panel.response.ApiResponse;
import com.reseller.panel.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final JwtUtils jwtUtil;

    private final UserService userService;

    // ✅ Create User (Admin)
    @PostMapping("/api/admin/users")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@RequestBody UserRequest request) {

        UserResponse response = userService.createUser(request);

        return ResponseEntity.ok(
                ApiResponse.success(response, "User created successfully")
        );
    }

    // ✅ Login
    @PostMapping("/api/auth/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {

        // Authenticate user
        LoginResponse response = userService.login(
                request.getUsername(),
                request.getPassword()
        );

        // Generate JWT
        String token = jwtUtil.generateToken(request.getUsername(),response.getRole());

        response.setToken(token); // assuming your DTO has token field

        return ResponseEntity.ok(
                ApiResponse.success(response, "Login successful")
        );
    }

    // ✅ Get All Users
    @GetMapping("/api/admin/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {

        List<UserResponse> users = userService.getAllUsers();

        return ResponseEntity.ok(
                ApiResponse.success(users, "Users fetched successfully")
        );
    }

    // ✅ Get User By ID
    @GetMapping("/api/admin/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {

        UserResponse user = userService.getUserById(id);

        return ResponseEntity.ok(
                ApiResponse.success(user, "User fetched successfully")
        );
    }
}