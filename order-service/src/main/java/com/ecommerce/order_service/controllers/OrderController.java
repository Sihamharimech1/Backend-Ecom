package com.ecommerce.order_service.controllers;

import com.ecommerce.order_service.clients.ClientRestClient;
import com.ecommerce.order_service.clients.ProductRestClient;
import com.ecommerce.order_service.entities.Order;
import com.ecommerce.order_service.models.ClientDTO;
import com.ecommerce.order_service.models.OrderResponse; // New DTO
import com.ecommerce.order_service.models.ProductDTO;
import com.ecommerce.order_service.repositories.OrderRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping("/orders")
public class OrderController {

   @Autowired
   private OrderRepository orderRepository;
   @Autowired
   private ProductRestClient productRestClient;
   @Autowired
   private ClientRestClient clientRestClient;

   @GetMapping
   public List<Order> getAllOrders() {
      return orderRepository.findAll();
   }

   @GetMapping("/{id}")
   public OrderResponse getOrderById(@PathVariable Long id) {
      Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found"));

      ClientDTO client = clientRestClient.findClientById(order.getClientId());
      ProductDTO product = productRestClient.findProductById(order.getProductId());

      return mapToResponse(order, client, product);
   }


   @GetMapping("/client/{clientId}")
   public List<OrderResponse> getOrdersByClientId(@PathVariable Long clientId) {
      List<Order> orders = orderRepository.findByClientId(clientId);

      return orders.stream().map(order -> {
         ProductDTO product = null;
         try {
            // Log the attempt
            System.out.println("Order Service calling Product Service for ID: " + order.getProductId());

            product = productRestClient.findProductById(order.getProductId());

            // LOG THE RESULT: check your console for this!
            if (product != null) {
               System.out.println("Successfully found product: " + product.getName());
            } else {
               System.out.println("Product Service returned NULL for ID: " + order.getProductId());
            }
         } catch (Exception e) {
            System.err.println("Feign error fetching product: " + e.getMessage());
         }

         ClientDTO client = clientRestClient.findClientById(order.getClientId());
         return mapToResponse(order, client, product);
      }).toList();
   }

   @DeleteMapping("/{id}")
   public void deleteOrder(@PathVariable Long id) {
      Order order = orderRepository.findById(id)
              .orElseThrow(() -> new RuntimeException("Order not found"));

      orderRepository.delete(order);
      System.out.println("Order #" + id + " has been successfully deleted.");
   }
   // Order Service - OrderController.java
   @PostMapping
   public OrderResponse placeOrder(@RequestBody OrderRequest request) {
      // 1. Check if product exists
      ProductDTO product = productRestClient.findProductById(request.getProductId());

      if (product.getQuantity() < request.getQuantity()) {
         throw new RuntimeException("This scent has just been acquired by someone else. Sold out.");
      }

      // 2. THIS IS THE KEY: Call the other service to update MySQL
      productRestClient.reduceStock(request.getProductId(), request.getQuantity());

      // 3. Save the order record
      Order order = Order.builder()
              .clientId(request.getClientId())
              .productId(request.getProductId())
              .quantity(request.getQuantity())
              .orderDate(LocalDateTime.now())
              .status("CONFIRMED")
              .totalAmount(product.getPrice() * request.getQuantity())
              .build();

      return mapToResponse(orderRepository.save(order),
              clientRestClient.findClientById(request.getClientId()),
              product);
   }

   private OrderResponse mapToResponse(Order order, ClientDTO client, ProductDTO product) {
      // Add a debug print here to see if the object is null at the moment of mapping
      System.out.println("Mapping Order #" + order.getId() + " with Product: " +
              (product != null ? product.getName() : "NULL"));

      return OrderResponse.builder()
              .id(order.getId())
              .client(client)
              .product(product) // If this is null here, it will be null in React
              .quantity(order.getQuantity())
              .totalAmount(order.getTotalAmount())
              .orderDate(order.getOrderDate())
              .status(order.getStatus())
              .build();
   }

   @Data
   public static class OrderRequest {
      private Long clientId;
      private Long productId;
      private Integer quantity;
   }
}