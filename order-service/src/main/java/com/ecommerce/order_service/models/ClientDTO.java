package com.ecommerce.order_service.models;

import lombok.Data;

@Data
public class ClientDTO {
   private Long id;
   private String nom;
   private String prenom;
   private String email;
}