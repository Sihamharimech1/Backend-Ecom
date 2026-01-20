package com.ecommerce.order_service.models;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {
   private Long id;
   private ClientDTO client;
   private ProductDTO product; // The frontend looks for order.product.name
   private Integer quantity;
   private Double totalAmount;
   private LocalDateTime orderDate;
   private String status;
}