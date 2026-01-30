package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.Task;
import java.time.LocalDate;

import com.example.taskmanagement.model.TaskComment;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.service.TaskService;
import com.example.taskmanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {
    
    @Autowired
    private TaskService taskService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private TaskRepository taskRepository;  // ADDED THIS

    @PostMapping
    public ResponseEntity<?> createTask(@RequestBody Map<String, Object> request) {
        try {
            Task task = new Task();
            task.setTitle((String) request.get("title"));
            task.setDescription((String) request.get("description"));
            task.setPriority((String) request.get("priority"));
            task.setStatus("ASSIGNED");
            task.setCategory((String) request.get("category"));
            task.setDueDate(java.time.LocalDate.parse((String) request.get("dueDate")));
            
            Long assignedToId = Long.valueOf(request.get("assignedToId").toString());
            User assignedTo = userService.findById(assignedToId)
                .orElseThrow(() -> new RuntimeException("Worker not found"));
            task.setAssignedTo(assignedTo);
            
            // Set creator (you can get from authentication context)
            // For now using admin ID 1
            User creator = userService.findById(1L).orElse(null);
            task.setCreatedBy(creator);
            
            Task savedTask = taskService.createTask(task);
            return ResponseEntity.ok(savedTask);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    @GetMapping("/assigned/{userId}")
    public ResponseEntity<List<Task>> getAssignedTasks(@PathVariable Long userId) {
        List<Task> tasks = taskRepository.findByAssignedTo_Id(userId);  // NOW THIS WORKS
        return ResponseEntity.ok(tasks);
    }

    @GetMapping
    public ResponseEntity<?> getAllTasks() {
        try {
            return ResponseEntity.ok(taskService.getAllTasks());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/my-tasks")
    public ResponseEntity<?> getMyTasks(@RequestParam Long userId) {
        try {
            User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            return ResponseEntity.ok(taskService.getTasksByAssignedTo(user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTask(@PathVariable Long id) {
        try {
            Task task = taskService.getTaskById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
            return ResponseEntity.ok(task);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateTaskStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        
        try {
            Optional<Task> taskOpt = taskRepository.findById(id);
            if (taskOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Task task = taskOpt.get();
            String newStatus = statusUpdate.get("status");
            String reason = statusUpdate.get("reason");
            
            if (newStatus != null) {
                task.setStatus(newStatus);
            }
            
            // If NOT_COMPLETED, save the reason
            if ("NOT_COMPLETED".equals(newStatus) && reason != null) {
                task.setNotCompletedReason(reason);
            }
            
            task.setUpdatedAt(LocalDateTime.now());
            Task savedTask = taskRepository.save(task);  // NOW THIS WORKS
            
            return ResponseEntity.ok(savedTask);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        try {
            taskService.deleteTask(id);
            return ResponseEntity.ok("Task deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addComment(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            Task task = taskService.getTaskById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
            
            TaskComment comment = new TaskComment();
            comment.setTask(task);
            comment.setComment((String) request.get("text"));
            
            Long userId = Long.valueOf(request.get("userId").toString());
            User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            comment.setUser(user);
            
            TaskComment savedComment = taskService.addComment(comment);
            return ResponseEntity.ok(savedComment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    @GetMapping("/stats/yesterday")
    public ResponseEntity<?> getYesterdayStats() {
        try {
            LocalDate yesterday = LocalDate.now().minusDays(1);
            
            // Get all tasks that were due yesterday or completed yesterday
            List<Task> yesterdayTasks = taskRepository.findAll().stream()
                .filter(task -> {
                    // Check if task was due yesterday or completed yesterday
                    boolean dueDateMatch = task.getDueDate() != null && 
                                          task.getDueDate().equals(yesterday);
                    boolean completedMatch = task.getCompletedAt() != null && 
                                            task.getCompletedAt().toLocalDate().equals(yesterday);
                    return dueDateMatch || completedMatch;
                })
                .collect(Collectors.toList());
            
            long totalTasks = yesterdayTasks.size();
            long completedTasks = yesterdayTasks.stream()
                .filter(task -> "COMPLETED".equals(task.getStatus()))
                .count();
            
            int percentage = totalTasks > 0 ? (int)((completedTasks * 100) / totalTasks) : 0;
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("total", totalTasks);
            stats.put("completed", completedTasks);
            stats.put("percentage", percentage);
            stats.put("date", yesterday);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<?> getComments(@PathVariable Long id) {
        try {
            Task task = taskService.getTaskById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
            return ResponseEntity.ok(taskService.getCommentsByTask(task));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Error: " + e.getMessage());
        }
    }
}
