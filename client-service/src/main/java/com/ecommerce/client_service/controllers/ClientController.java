package com.ecommerce.client_service.controllers;

import com.ecommerce.client_service.config.JwtUtil;
import com.ecommerce.client_service.dto.ClientResponse;
import com.ecommerce.client_service.dto.LoginRequest;
import com.ecommerce.client_service.dto.RegisterRequest;
import com.ecommerce.client_service.entities.Client;
import com.ecommerce.client_service.repositories.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/clients")
public class ClientController {

   @Autowired
   private ClientRepository clientRepository;

   @Autowired
   private PasswordEncoder passwordEncoder;

   @Autowired
   private JwtUtil jwtUtil;

   @GetMapping
   public List<ClientResponse> getAllClients() {
      return clientRepository.findAll().stream()
              .map(this::mapToResponse)
              .collect(Collectors.toList());
   }
   @GetMapping("/{id}")
   public ClientResponse getClientById(@PathVariable Long id) {
      return clientRepository.findById(id)
              .map(this::mapToResponse)
              .orElseThrow(() -> new RuntimeException("Client not found with id: " + id));
   }
   @GetMapping("/profile")
   public ClientResponse getProfile(@RequestParam String email) {

      Client client = clientRepository.findByEmail(email)
              .orElseThrow(() -> new RuntimeException("Client not found"));

      return mapToResponse(client);
   }


   @PostMapping("/register")
   public ResponseEntity<?> registerClient(@RequestBody RegisterRequest request) {

      if (clientRepository.findByEmail(request.getEmail()).isPresent()) {
         return ResponseEntity.badRequest().body("Email already in use");
      }

      Client client = Client.builder()
              .nom(request.getNom())
              .prenom(request.getPrenom())
              .email(request.getEmail())
              .password(passwordEncoder.encode(request.getPassword()))
              .address(request.getAddress())
              .telephone(request.getTelephone())
              .role("CUSTOMER")
              .build();

      Client savedClient = clientRepository.save(client);
      return ResponseEntity.ok(mapToResponse(savedClient));
   }

   @PostMapping("/login")
   public ResponseEntity<?> loginClient(@RequestBody LoginRequest request) {
      Client client = clientRepository.findByEmail(request.getEmail())
              .orElse(null);

      if (client == null || !passwordEncoder.matches(request.getPassword(), client.getPassword())) {
         return ResponseEntity.status(401).body("Invalid email or password");
      }

      // PASS BOTH EMAIL AND ROLE HERE:
      String token = jwtUtil.generateToken(client.getEmail(), client.getRole());

      return ResponseEntity.ok(java.util.Map.of(
              "token", token,
              "client", mapToResponse(client)
      ));
   }

   private ClientResponse mapToResponse(Client client) {
      return ClientResponse.builder()
              .id(client.getId())
              .nom(client.getNom())
              .prenom(client.getPrenom())
              .email(client.getEmail())
              .address(client.getAddress())
              .telephone(client.getTelephone())
              .role(client.getRole())
              .build();
   }
}
