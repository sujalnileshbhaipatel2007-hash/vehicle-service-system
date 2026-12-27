
package com.example.vehicle.service;

import com.example.vehicle.dto.LoginRequestDTO;
import com.example.vehicle.dto.RegisterRequestDTO;
import com.example.vehicle.entity.User;
import com.example.vehicle.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Constructor Injection
    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // USER REGISTRATION
    public String register(RegisterRequestDTO dto) {

        // Check duplicate email
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Email already exists");
        }

        // Create new User entity
        User user = new User();

        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());

        // Hash password using BCrypt
        user.setPassword(
                passwordEncoder.encode(dto.getPassword())
        );

        // Assign role from backend
        user.setRole("USER");

        // Save user in MySQL
        userRepository.save(user);

        return "Successfully registered";
    }

    // USER LOGIN
    public String login(LoginRequestDTO loginRequestDTO) {

        // Find user by email
        User user = userRepository
                .findByEmail(loginRequestDTO.getEmail())
                .orElse(null);

        if (user == null) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        // Verify entered password against BCrypt hash
        if (!passwordEncoder.matches(
                loginRequestDTO.getPassword(),
                user.getPassword())) {

            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        // Generate JWT after successful login
        return jwtService.generateToken(user.getEmail());
    }
}
