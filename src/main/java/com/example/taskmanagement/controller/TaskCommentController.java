package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskComment;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskCommentRepository;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "*")
public class TaskCommentController {
    
    @Autowired
    private TaskCommentRepository commentRepository;
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Get all comments for a task
    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<Map<String, Object>>> getTaskComments(@PathVariable Long taskId) {
        List<TaskComment> comments = commentRepository.findCommentsWithUserByTaskId(taskId);
        List<Map<String, Object>> response = new ArrayList<>();
        
        for (TaskComment comment : comments) {
            Map<String, Object> commentMap = new HashMap<>();
            commentMap.put("id", comment.getId());
            commentMap.put("taskId", comment.getTask().getId());
            commentMap.put("comment", comment.getComment());
            commentMap.put("createdAt", comment.getCreatedAt());
            commentMap.put("updatedAt", comment.getUpdatedAt());
            commentMap.put("isInternal", comment.getIsInternal());
            
            // User details
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", comment.getUser().getId());
            userMap.put("name", comment.getUser().getName());
            userMap.put("username", comment.getUser().getUsername());
            userMap.put("role", comment.getUser().getRole());
            commentMap.put("user", userMap);
            
            response.add(commentMap);
        }
        
        return ResponseEntity.ok(response);
    }
    
    // Add a new comment to a task
    @PostMapping
    public ResponseEntity<?> addComment(@RequestBody Map<String, Object> request) {
        try {
            Long taskId = Long.valueOf(request.get("taskId").toString());
            Long userId = Long.valueOf(request.get("userId").toString());
            String commentText = request.get("comment").toString();
            
            Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
            
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            TaskComment comment = new TaskComment();
            comment.setTask(task);
            comment.setUser(user);
            comment.setComment(commentText);
            comment.setCreatedAt(LocalDateTime.now());
            comment.setUpdatedAt(LocalDateTime.now());
            
            if (request.containsKey("isInternal")) {
                comment.setIsInternal(Boolean.valueOf(request.get("isInternal").toString()));
            }
            
            TaskComment saved = commentRepository.save(comment);
            
            // Return with user details
            Map<String, Object> response = new HashMap<>();
            response.put("id", saved.getId());
            response.put("taskId", saved.getTask().getId());
            response.put("comment", saved.getComment());
            response.put("createdAt", saved.getCreatedAt());
            
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("name", user.getName());
            userMap.put("role", user.getRole());
            response.put("user", userMap);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    // Delete a comment
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id) {
        try {
            commentRepository.deleteById(id);
            return ResponseEntity.ok().body("Comment deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    // Update a comment
    @PutMapping("/{id}")
    public ResponseEntity<?> updateComment(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            TaskComment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
            
            comment.setComment(request.get("comment"));
            comment.setUpdatedAt(LocalDateTime.now());
            
            TaskComment updated = commentRepository.save(comment);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    // Get comment count for a task
    @GetMapping("/task/{taskId}/count")
    public ResponseEntity<Long> getCommentCount(@PathVariable Long taskId) {
        Long count = commentRepository.countByTaskId(taskId);
        return ResponseEntity.ok(count);
    }
}
