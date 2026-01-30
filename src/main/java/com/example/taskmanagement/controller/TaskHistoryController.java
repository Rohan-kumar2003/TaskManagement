package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.TaskHistory;
import com.example.taskmanagement.repository.TaskHistoryRepository;
import com.example.taskmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = "*")
public class TaskHistoryController {
    
    @Autowired
    private TaskHistoryRepository historyRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<TaskHistory>> getTaskHistory(@PathVariable Long taskId) {
        List<TaskHistory> history = historyRepository.findByTaskIdOrderByCreatedAtDesc(taskId);
        
        // Populate user names
        history.forEach(record -> {
            userRepository.findById(record.getUserId()).ifPresent(user -> {
                record.setUserName(user.getName());
            });
        });
        
        return ResponseEntity.ok(history);
    }
    
    @PostMapping
    public ResponseEntity<TaskHistory> addHistory(@RequestBody TaskHistory history) {
        TaskHistory saved = historyRepository.save(history);
        return ResponseEntity.ok(saved);
    }
}
