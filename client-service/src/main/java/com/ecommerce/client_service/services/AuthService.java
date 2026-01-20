package com.ecommerce.client_service.services;

import com.ecommerce.client_service.config.JwtUtil;
import com.ecommerce.client_service.dto.*;
import com.ecommerce.client_service.entities.Client;
import com.ecommerce.client_service.repositories.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(ClientRepository clientRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse login(LoginRequest request) {
        Client client = clientRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), client.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(client.getEmail(), client.getRole());

        return AuthResponse.builder()
                .id(client.getId())
                .email(client.getEmail())
                .role(client.getRole())
                .token(token)
                .build();
    }

    public void register(RegisterRequest req) {

        // 1. Check if email already exists
        if (clientRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // 2. Create client
        Client client = Client.builder()
                .nom(req.getNom())
                .prenom(req.getPrenom())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role("USER")
                .build();

        // 3. Save to DB
        clientRepository.save(client);
    }

}
