package com.ecommerce.client_service.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ecommerce.client_service.entities.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {
   Optional<Client> findByEmail(String email);

   boolean existsByEmail(String email);
}