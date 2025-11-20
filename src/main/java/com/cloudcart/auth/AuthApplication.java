package com.cloudcart.auth;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import jakarta.annotation.PostConstruct;

@SpringBootApplication
@RestController
@RequestMapping("/api/auth")
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }

    @Value("${JWT_SECRET:defaultSecretKeyMustBeLongEnoughToSatisfyHS256}")
    private String secretKey;

    private final Map<String, String> userDb = new HashMap<>();

    @PostConstruct
    public void init() {
        // Mock user
        userDb.put("admin", "password123");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        String password = userDb.get(request.username());
        
        if (password != null && password.equals(request.password())) {
            String token = Jwts.builder()
                    .setSubject(request.username())
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + 3600000)) // 1 hour
                    .signWith(Keys.hmacShaKeyFor(secretKey.getBytes()), SignatureAlgorithm.HS256)
                    .compact();
            return ResponseEntity.ok(new TokenResponse(token));
        }
        return ResponseEntity.status(401).body("Invalid credentials");
    }

    @GetMapping("/health")
    public String health() {
        return "Auth Service is up";
    }
}

record LoginRequest(String username, String password) {}
record TokenResponse(String token) {}
