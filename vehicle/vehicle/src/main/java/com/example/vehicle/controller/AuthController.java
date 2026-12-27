package com.example.vehicle.controller;

import com.example.vehicle.dto.LoginRequestDTO;
import com.example.vehicle.dto.RegisterRequestDTO;
import com.example.vehicle.entity.User;
import com.example.vehicle.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public String register(@jakarta.validation.Valid @RequestBody RegisterRequestDTO registerRequestDTO) {
        return authService.register(registerRequestDTO);
    }

    @PostMapping("/login")
    public String login(@jakarta.validation.Valid @RequestBody LoginRequestDTO loginRequestDTO) {
        return authService.login(loginRequestDTO);
    }

    @org.springframework.web.bind.annotation.GetMapping("/me")
    public java.util.Map<String, String> me(
            @org.springframework.security.core.annotation.AuthenticationPrincipal com.example.vehicle.entity.User user) {
        return java.util.Map.of("username", user.getUsername(), "email", user.getEmail(), "role", user.getRole());
    }
}
