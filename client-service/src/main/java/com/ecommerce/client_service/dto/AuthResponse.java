package com.ecommerce.client_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class AuthResponse {
    private Long id;
    private String email;
    private String role;
    private String token;
}
