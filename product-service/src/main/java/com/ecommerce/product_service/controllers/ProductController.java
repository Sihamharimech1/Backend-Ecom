package com.ecommerce.product_service.controllers;

import com.ecommerce.product_service.entities.Product;
import com.ecommerce.product_service.model.ProductRequest;
import com.ecommerce.product_service.model.ProductResponse;
import com.ecommerce.product_service.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/products")
public class ProductController {

   @Autowired
   private ProductRepository productRepository;

   // GET all products
   @GetMapping
   public List<ProductResponse> getAllProducts() {
      return productRepository.findAll().stream()
              .map(this::mapToResponse)
              .collect(Collectors.toList());
   }

   // GET product by ID
   @GetMapping("/{id}")
   public ProductResponse getProductById(@PathVariable Long id) {
      Product product = productRepository.findById(id)
              .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
      return mapToResponse(product);
   }

   // CREATE product
   @PostMapping
   public ProductResponse saveProduct(@RequestBody ProductRequest request) {
      Product product = Product.builder()
              .name(request.getName())
              .description(request.getDescription())
              .price(request.getPrice())
              .quantity(request.getQuantity())
              .image(request.getImage())
              .build();
      return mapToResponse(productRepository.save(product));
   }

   // Product Service - ProductController.java
   @PutMapping("/{id}/reduce-stock")
   public ResponseEntity<?> reduceStock(@PathVariable Long id, @RequestParam Integer quantity) {
      return productRepository.findById(id).map(product -> {
         if (product.getQuantity() < quantity) {
            return ResponseEntity.badRequest().body("Insufficient stock");
         }
         product.setQuantity(product.getQuantity() - quantity);
         productRepository.save(product);
         return ResponseEntity.ok().build();
      }).orElse(ResponseEntity.notFound().build());
   }
   // UPDATE product
   @PutMapping("/{id}")
   public ProductResponse updateProduct(@PathVariable Long id, @RequestBody ProductRequest request) {
      Product product = productRepository.findById(id)
              .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

      product.setName(request.getName());
      product.setDescription(request.getDescription());
      product.setPrice(request.getPrice());
      product.setQuantity(request.getQuantity());
      product.setImage(request.getImage());

      return mapToResponse(productRepository.save(product));
   }

   // DELETE product
   @DeleteMapping("/{id}")
   public void deleteProduct(@PathVariable Long id) {
      productRepository.deleteById(id);
   }

   // Helper to convert entity to response DTO
   private ProductResponse mapToResponse(Product product) {
      return ProductResponse.builder()
              .id(product.getId())
              .name(product.getName())
              .description(product.getDescription())
              .price(product.getPrice())
              .quantity(product.getQuantity())
              .image(product.getImage())
              .build();
   }
}
