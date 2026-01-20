package com.ecommerce.client_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClientResponse {
   private Long id;
   private String nom;
   private String prenom;
   private String email;
   private String address;
   private String telephone;
   private String role;
}