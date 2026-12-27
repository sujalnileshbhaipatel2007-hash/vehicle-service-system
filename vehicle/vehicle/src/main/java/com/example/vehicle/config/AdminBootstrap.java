package com.example.vehicle.config;

import com.example.vehicle.entity.User;
import com.example.vehicle.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the ADMIN account named by ADMIN_EMAIL / ADMIN_PASSWORD. Does nothing if either is unset. */
@Component
public class AdminBootstrap implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdminBootstrap(UserRepository users, PasswordEncoder encoder,
                          @Value("${app.admin.email}") String email,
                          @Value("${app.admin.password}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() || password.isBlank()) return;
        if (password.length() < 8) throw new IllegalStateException("ADMIN_PASSWORD must be at least 8 characters");
        User user = users.findByEmail(email).orElseGet(User::new);
        if (user.getUsername() == null) user.setUsername("Admin");
        user.setEmail(email);
        // Reset the password too, so someone who pre-registered this email gains nothing
        user.setPassword(encoder.encode(password));
        user.setRole("ADMIN");
        users.save(user);
    }
}
