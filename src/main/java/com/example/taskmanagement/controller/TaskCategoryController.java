package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.TaskCategory;
import com.example.taskmanagement.repository.TaskCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class TaskCategoryController {
    
    @Autowired
    private TaskCategoryRepository categoryRepository;
    
    @GetMapping
    public ResponseEntity<List<TaskCategory>> getAllCategories() {
        return ResponseEntity.ok(categoryRepository.findAll());
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<TaskCategory>> getActiveCategories() {
        return ResponseEntity.ok(categoryRepository.findByIsActiveTrue());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TaskCategory> getCategoryById(@PathVariable Long id) {
        return categoryRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<TaskCategory> createCategory(@RequestBody TaskCategory category) {
        TaskCategory saved = categoryRepository.save(category);
        return ResponseEntity.ok(saved);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TaskCategory> updateCategory(@PathVariable Long id, @RequestBody TaskCategory category) {
        if (!categoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        category.setId(id);
        TaskCategory updated = categoryRepository.save(category);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        if (!categoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        categoryRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
