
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
    private final JwtService jwtService;

    // Constructor injection
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Signup: Register a new user
    public void signup(SignupRequest request) {

        // Check whether username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        // Hash the password using BCrypt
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

    // Login: Verify credentials and generate JWT
    public String login(LoginRequest request) {

        // Find user by username
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() ->
                        new RuntimeException("Invalid username or password"));

        // Verify entered password against hashed password
        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        // Reject incorrect password
        if (!passwordMatches) {
            throw new RuntimeException("Invalid username or password");
        }

        // Generate JWT token after successful login
        return jwtService.generateToken(user.getUsername());
    }
}
