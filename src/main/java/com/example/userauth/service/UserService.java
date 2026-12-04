
package com.example.userauth.service;

import com.example.userauth.dto.SignupRequest;
import com.example.userauth.dto.LoginRequest;
import com.example.userauth.entity.User;
import com.example.userauth.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Signup: Register a new user
    public void signup(SignupRequest request) {

        // Check whether username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        // Hash the password
        String hashedPassword =
                passwordEncoder.encode(request.getPassword());

        // Create User object
        User user = new User(
                request.getUsername(),
                hashedPassword
        );

        // Save user in database
        userRepository.save(user);
    }

    // Login: Verify existing user credentials
    public boolean login(LoginRequest request) {

        // Find user by username
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Compare entered password with stored BCrypt hash
        return passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );
    }
}
