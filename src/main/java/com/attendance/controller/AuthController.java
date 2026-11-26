package com.attendance.attendance_management.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.attendance.attendance_management.dto.LoginRequest;
import com.attendance.attendance_management.dto.LoginResponse;
import com.attendance.attendance_management.entity.User;
import com.attendance.attendance_management.service.JwtService;
import com.attendance.attendance_management.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(
            UserService userService,
            JwtService jwtService) {

        this.userService = userService;
        this.jwtService = jwtService;
    }

    // User Registration API
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(
            @RequestBody User user) {

        User savedUser = userService.registerUser(user);

        Map<String, Object> response = Map.of(
                "message", "User registered successfully!",
                "userId", savedUser.getUserId(),
                "username", savedUser.getUsername(),
                "email", savedUser.getEmail(),
                "role", savedUser.getRole()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // User Login API
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(
            @RequestBody LoginRequest request) {

        User user = userService.authenticateUser(
                request.getUsername(),
                request.getPassword()
        );

        // Generate JWT Token
        String token = jwtService.generateToken(user.getUsername());

        LoginResponse response = new LoginResponse(
                token,
                "Bearer",
                user.getUsername(),
                user.getRole(),
                "Login successful!"
        );

        return ResponseEntity.ok(response);
    }
}
