package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private TaskRepository taskRepository;

    @GetMapping("/workers")
    public ResponseEntity<?> getWorkers() {
        try {
            List<User> workers = userService.findByRoleAndIsActive("WORKER", true);
            System.out.println("Workers found: " + workers.size());
            
            List<Map<String, Object>> response = workers.stream().map(worker -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", worker.getId());
                map.put("name", worker.getName());
                map.put("username", worker.getUsername());
                map.put("email", worker.getEmail());
                map.put("isActive", worker.getIsActive());
                map.put("department", worker.getDepartment());
                map.put("taskCount", taskRepository.findByAssignedTo(worker).size());
                return map;
            }).collect(Collectors.toList());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllUsers() {
        try {
            return ResponseEntity.ok(userService.findAll());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        try {
            User savedUser = userService.register(user);
            return ResponseEntity.ok(savedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/toggle-status")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long id) {
        try {
            User user = userService.toggleUserStatus(id);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteById(id);
            return ResponseEntity.ok("User deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }
    
    // ========== ADD THESE NEW METHODS BELOW ==========
    
    // Get users based on role (for role-based access control)
    @GetMapping("/by-role")
    public ResponseEntity<?> getUsersByRole(
            @RequestHeader("User-Role") String userRole,
            @RequestHeader("User-Id") Long userId) {
        try {
            List<User> users = new ArrayList<>();
            
            if ("OWNER".equals(userRole)) {
                // Owner sees ALL users (Managers + Workers)
                users = userService.findByRoleIn(Arrays.asList("MANAGER", "WORKER"));
            } else if ("MANAGER".equals(userRole)) {
                // Manager sees only WORKERS assigned to them
                users = userService.findWorkersByManagerId(userId);
            }
            
            // Format response
            List<Map<String, Object>> response = users.stream().map(user -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", user.getId());
                map.put("name", user.getName());
                map.put("username", user.getUsername());
                map.put("email", user.getEmail());
                map.put("role", user.getRole());
                map.put("isActive", user.getIsActive());
                map.put("department", user.getDepartment());
                return map;
            }).collect(Collectors.toList());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }
    
    // Get workers by manager (for Manager role)
    @GetMapping("/workers/manager/{managerId}")
    public ResponseEntity<?> getWorkersByManager(@PathVariable Long managerId) {
        try {
            List<User> workers = userService.findWorkersByManagerId(managerId);
            
            List<Map<String, Object>> response = workers.stream().map(worker -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", worker.getId());
                map.put("name", worker.getName());
                map.put("username", worker.getUsername());
                map.put("email", worker.getEmail());
                map.put("department", worker.getDepartment());
                map.put("taskCount", taskRepository.findByAssignedTo(worker).size());
                return map;
            }).collect(Collectors.toList());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }
    
    // Get all managers (for Owner role)
    @GetMapping("/managers")
    public ResponseEntity<?> getAllManagers() {
        try {
            List<User> managers = userService.findAllManagers();
            
            List<Map<String, Object>> response = managers.stream().map(manager -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", manager.getId());
                map.put("name", manager.getName());
                map.put("username", manager.getUsername());
                map.put("email", manager.getEmail());
                map.put("department", manager.getDepartment());
                return map;
            }).collect(Collectors.toList());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }
}
