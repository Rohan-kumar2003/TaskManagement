package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.dto.LoginRequest;
import com.example.taskmanagement.model.dto.LoginResponse;
import com.example.taskmanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            System.out.println("=== Login Attempt ===");
            System.out.println("Username: " + request.getUsername());
            
            LoginResponse response = userService.login(request);
            
            System.out.println("Login successful!");
            System.out.println("User ID: " + response.getUserId());
            System.out.println("Role: " + response.getRole());
            System.out.println("===================");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            System.out.println("===================");
            
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("error", "Unauthorized");
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }
    
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logged out successfully");
        return ResponseEntity.ok(response);
    }
    @GetMapping("/generate-password/{password}")
    public ResponseEntity<?> generatePassword(@PathVariable String password) {
        try {
            // Use the same passwordEncoder from UserService
            org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder = 
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
            
            String encoded = encoder.encode(password);
            
            Map<String, String> result = new HashMap<>();
            result.put("plainPassword", password);
            result.put("encodedPassword", encoded);
            result.put("length", String.valueOf(encoded.length()));
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.ok("Error: " + e.getMessage());
        }
    }

    
    @GetMapping("/test")
    public ResponseEntity<?> test() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "API is working");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(response);
    }
}
