package com.ecommerce.order_service.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true) // This prevents errors if services have extra fields
public class ProductDTO {
   private Long id;
   private String name;
   private String description;
   private Double price;
   private Integer quantity;
   private String image;
}