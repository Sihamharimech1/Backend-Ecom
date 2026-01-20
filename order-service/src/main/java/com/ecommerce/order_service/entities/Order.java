package com.ecommerce.order_service.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   private Long clientId;
   private Long productId;
   private Integer quantity;
   private Double totalAmount;
   private LocalDateTime orderDate;
   private String status;
}