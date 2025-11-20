package com.cloudcart.order;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.UUID;

@SpringBootApplication
@RestController
@RequestMapping("/api/orders")
public class OrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
    }

    @Value("${PRODUCT_SERVICE_URL}")
    private String productServiceUrl;

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }

    @PostMapping("/checkout")
    public Order checkout(@RequestBody OrderRequest request, RestTemplate restTemplate) {
        double total = 0.0;
        
        // Simplified checkout logic
        for (OrderItem item : request.items()) {
            // Call Product Service to check price/validity
            ProductDto product = restTemplate.getForObject(
                productServiceUrl + "/api/products/" + item.productId(), 
                ProductDto.class
            );
            
            if (product != null) {
                total += product.price() * item.quantity();
            }
            // In real app, we would call decrement stock endpoint here
        }

        return new Order(UUID.randomUUID().toString(), total, "CONFIRMED");
    }
}

record OrderItem(String productId, int quantity) {}
record OrderRequest(List<OrderItem> items) {}
record Order(String orderId, double totalAmount, String status) {}
record ProductDto(String id, String name, double price) {}
