
package com.example.userauth.controller;

import com.example.userauth.dto.SignupRequest;
import com.example.userauth.dto.LoginRequest;
import com.example.userauth.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Constructor injection
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Signup API
    @PostMapping("/signup")
    public ResponseEntity<?> signup(
            @Valid @RequestBody SignupRequest request) {

        userService.signup(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "User registered successfully"
                ));
    }

    // Login API
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request) {

        String token = userService.login(request);

        return ResponseEntity.ok(
                Map.of(
                        "message", "Login successful",
                        "token", token
                )
        );
    }

    // Protected Profile API
    @GetMapping("/profile")
    public ResponseEntity<?> profile(
            Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity.ok(
                Map.of(
                        "message", "Welcome to your profile",
                        "username", username
                )
        );
    }
}
