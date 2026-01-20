package com.ecommerce.order_service.clients;

import com.ecommerce.order_service.models.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

// Order Service - ProductRestClient.java
@FeignClient(name = "product-service")
public interface ProductRestClient {

   @GetMapping("/products/{id}")
   ProductDTO findProductById(@PathVariable("id") Long id);

   // Ensure the path is /products/{id}/reduce-stock to match your RequestMapping
   @PutMapping("/products/{id}/reduce-stock")
   void reduceStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity);
}