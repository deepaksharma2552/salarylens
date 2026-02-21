package com.salarylens.service;

import com.salarylens.entity.User;
import com.salarylens.repository.UserRepository;
import com.salarylens.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * AuthService — handles user registration, login, and JWT issuance.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository        userRepo;
    private final PasswordEncoder       passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtUtils              jwtUtils;

    /** Register a new USER-role account. */
    @Transactional
    public Map<String, String> register(String email, String password) {
        if (userRepo.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }

        User user = User.builder()
            .email(email)
            .password(passwordEncoder.encode(password))
            .role(User.Role.USER)
            .build();

        userRepo.save(user);

        String token = jwtUtils.generateToken(email);
        return Map.of("token", token, "email", email, "role", "USER");
    }

    /** Authenticate and return a JWT token. */
    public Map<String, String> login(String email, String password) {
        // Spring Security validates credentials via AuthenticationManager
        Authentication auth = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, password)
        );

        User user = userRepo.findByEmail(email).orElseThrow();
        String token = jwtUtils.generateToken(email);

        return Map.of("token", token, "email", email, "role", user.getRole().name());
    }
}
