package com.parking.service;

import com.parking.config.JwtUtil;
import com.parking.dto.AuthDTOs.*;
import com.parking.model.*;
import com.parking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            // Generic message - do not confirm/deny which emails are registered (enumeration protection)
            throw new RuntimeException("Registration failed. Please check your details and try again.");
        }

        User user = User.builder()
            .fullName(request.getFullName())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            // SECURITY: role is never taken from client input on the public registration
            // endpoint. Every self-registered account is a plain USER; only an existing
            // admin (via AdminController, which is @PreAuthorize("hasRole('ADMIN')")) can
            // create OPERATOR/ADMIN accounts. Previously this read request.getRole(),
            // which let anyone register as ROLE_ADMIN directly - a privilege escalation bug.
            .role(Role.ROLE_USER)
            .build();

        userRepository.save(user);
        String token = jwtUtil.generateToken(user);

        return AuthResponse.builder()
            .token(token)
            .email(user.getEmail())
            .fullName(user.getFullName())
            .role(user.getRole().name())
            .message("Registration successful")
            .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
            )
        );

        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtil.generateToken(user);

        return AuthResponse.builder()
            .token(token)
            .email(user.getEmail())
            .fullName(user.getFullName())
            .role(user.getRole().name())
            .message("Login successful")
            .build();
    }
}
