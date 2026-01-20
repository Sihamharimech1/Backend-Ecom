package com.ecommerce.order_service.clients;

import com.ecommerce.order_service.models.ClientDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "client-service", url = "http://localhost:8081") // whatever port your client-service runs on
public interface ClientRestClient {
   @GetMapping("/clients/{id}")
   ClientDTO findClientById(@PathVariable("id") Long id);
}
