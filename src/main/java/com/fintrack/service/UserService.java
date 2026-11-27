package com.fintrack.service;

import com.fintrack.dto.RegisterRequest;
import com.fintrack.dto.AuthResponse;
import com.fintrack.dto.request.LoginRequest;
import com.fintrack.entity.AppUser;
import com.fintrack.repository.AppUserRepository;
import com.fintrack.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // USER REGISTRATION
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        // Check whether email already exists
        if (userRepository.existsByEmail(request.getEmail())) {

            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        // Create new user
        AppUser user = new AppUser();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        // Encrypt password only once
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        // Save user in database
        AppUser savedUser = userRepository.save(user);

        return new AuthResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                "Registration successful");
    }

    // USER LOGIN
    public AuthResponse login(LoginRequest request) {

        // Find user using email
        AppUser user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password"));

        // Compare entered password with encrypted password
        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword());

        if (!passwordMatches) {

            throw new IllegalArgumentException(
                    "Invalid email or password");
        }

        // Generate JWT token after successful login
        String token = jwtService.generateToken(
                user.getEmail());

        return new AuthResponse(
                user.getId(),
                user.getEmail(),
                "Login successful",
                token);
    }
}