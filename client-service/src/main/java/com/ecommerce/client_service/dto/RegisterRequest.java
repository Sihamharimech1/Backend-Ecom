package com.ecommerce.client_service.dto;

import lombok.Data;

@Data
public class RegisterRequest {
   private String nom;
   private String prenom;
   private String email;
   private String password;
   private String address;
   private String telephone;
}