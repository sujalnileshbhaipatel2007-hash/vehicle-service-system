package com.example.vehicle.dto;

public class LoginRequestDTO {

    @jakarta.validation.constraints.NotBlank(message = "Email is required")
    private String email;
    @jakarta.validation.constraints.NotBlank(message = "Password is required")
    private String password;

    public LoginRequestDTO() {

    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
