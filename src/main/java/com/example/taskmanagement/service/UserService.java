package com.example.taskmanagement.service;

import com.example.taskmanagement.model.User;
import com.example.taskmanagement.model.dto.LoginRequest;
import com.example.taskmanagement.model.dto.LoginResponse;
import com.example.taskmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        System.out.println("=== Login Debug ===");
        System.out.println("Username: " + request.getUsername());
        System.out.println("Password: " + request.getPassword());
        
        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        System.out.println("User found: " + user.getName());
        System.out.println("User active: " + user.getIsActive());
        System.out.println("Password from DB: " + user.getPassword().substring(0, 20) + "...");
        
        if (!user.getIsActive()) {
            throw new RuntimeException("User account is deactivated");
        }

        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), user.getPassword());
        System.out.println("Password matches: " + passwordMatches);
        
        if (!passwordMatches) {
            throw new RuntimeException("Invalid username or password");
        }

        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setFullName(user.getName());
        response.setRole(user.getRole());
        response.setEmail(user.getEmail());
        response.setDepartment(user.getDepartment());

        System.out.println("Login successful!");
        System.out.println("===================");
        
        return response;
    }

    public User register(User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public List<User> findByRole(String role) {
        return userRepository.findByRole(role);
    }

    public List<User> findByRoleAndIsActive(String role, Boolean isActive) {
        return userRepository.findByRoleAndIsActive(role, isActive);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    public User toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsActive(!user.getIsActive());
        return userRepository.save(user);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }
    
    // ========== ADD THESE NEW METHODS BELOW ==========
    
    // Find users by multiple roles (for Owner to see Managers + Workers)
    public List<User> findByRoleIn(List<String> roles) {
        return userRepository.findByRoleIn(roles);
    }
    
    // Find workers assigned to a specific manager
    public List<User> findByManagerId(Long managerId) {
        return userRepository.findByManagerId(managerId);
    }
    
    // Get all active workers
    public List<User> findAllWorkers() {
        return userRepository.findAllWorkers();
    }
    
    // Get all active managers
    public List<User> findAllManagers() {
        return userRepository.findAllManagers();
    }
    
    // Get workers for a specific manager
    public List<User> findWorkersByManagerId(Long managerId) {
        return userRepository.findWorkersByManagerId(managerId);
    }
    
    // Get all non-owner users (Managers + Workers)
    public List<User> findAllNonOwners() {
        return userRepository.findAllNonOwners();
    }
}
