package com.example.auth.service;

import com.example.auth.dto.AuthResponse;
import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.RegisterRequest;
import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public AuthResponse register(RegisterRequest req) {
        if (req.getUsername() == null || req.getPassword() == null) {
            return new AuthResponse(false, "username and password required");
        }
        if (userRepository.existsByUsername(req.getUsername())) {
            return new AuthResponse(false, "username already exists");
        }
        String hash = passwordEncoder.encode(req.getPassword());
        User u = new User(req.getUsername(), hash);
        userRepository.save(u);
        return new AuthResponse(true, "registered");
    }

    public AuthResponse login(LoginRequest req) {
        Optional<User> ou = userRepository.findByUsername(req.getUsername());
        if (ou.isEmpty()) {
            return new AuthResponse(false, "invalid credentials");
        }
        User u = ou.get();
        if (!passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) {
            return new AuthResponse(false, "invalid credentials");
        }
        return new AuthResponse(true, "login successful");
    }
}
