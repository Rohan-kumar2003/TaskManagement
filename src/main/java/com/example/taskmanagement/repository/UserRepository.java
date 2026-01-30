package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByRole(String role);
    List<User> findByRoleAndIsActive(String role, Boolean isActive);
    
    // Find workers assigned to a specific manager
    List<User> findByManagerId(Long managerId);
    
    // Find users by multiple roles
    List<User> findByRoleIn(List<String> roles);
    
    // Get all workers (role = WORKER) - CHANGED fullName to name
    @Query("SELECT u FROM User u WHERE u.role = 'WORKER' AND u.isActive = true ORDER BY u.name")
    List<User> findAllWorkers();
    
    // Get all managers (role = MANAGER) - CHANGED fullName to name
    @Query("SELECT u FROM User u WHERE u.role = 'MANAGER' AND u.isActive = true ORDER BY u.name")
    List<User> findAllManagers();
    
    // Get workers for a specific manager - CHANGED fullName to name
    @Query("SELECT u FROM User u WHERE u.managerId = :managerId AND u.role = 'WORKER' AND u.isActive = true ORDER BY u.name")
    List<User> findWorkersByManagerId(@Param("managerId") Long managerId);
    
    // Get all users except owner - CHANGED fullName to name
    @Query("SELECT u FROM User u WHERE u.role IN ('MANAGER', 'WORKER') AND u.isActive = true ORDER BY u.role, u.name")
    List<User> findAllNonOwners();
}
