package com.ecommerce.client_service.controllers;

import com.ecommerce.client_service.dto.AuthResponse;
import com.ecommerce.client_service.dto.LoginRequest;
import com.ecommerce.client_service.dto.RegisterRequest;
import com.ecommerce.client_service.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest req) {
        service.register(req);
        // Make sure the string is INSIDE the parentheses
        return ResponseEntity.ok("Registered successfully");
    }
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(service.login(req));
    }
}
