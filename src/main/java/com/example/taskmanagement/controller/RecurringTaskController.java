package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.RecurringTask;
import com.example.taskmanagement.model.RecurringTaskCompletion;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.model.dto.RecurringTaskRequest;
import com.example.taskmanagement.repository.RecurringTaskRepository;
import com.example.taskmanagement.repository.RecurringTaskCompletionRepository;
import com.example.taskmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/recurring-tasks")
@CrossOrigin(origins = "*")
public class RecurringTaskController {

    @Autowired
    private RecurringTaskRepository recurringTaskRepository;
    
    @Autowired
    private RecurringTaskCompletionRepository completionRepository;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/worker/{userId}")
    public ResponseEntity<List<RecurringTask>> getWorkerRecurringTasks(@PathVariable Long userId) {
        List<RecurringTask> tasks = recurringTaskRepository.findByAssignedTo_IdAndIsActive(userId, true);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping
    public ResponseEntity<List<RecurringTask>> getAllRecurringTasks() {
        return ResponseEntity.ok(recurringTaskRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<RecurringTask> createRecurringTask(@RequestBody RecurringTaskRequest request) {
        RecurringTask task = new RecurringTask();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setFrequency(request.getFrequency());
        task.setIsActive(request.getIsActive());
        task.setCreatedAt(LocalDateTime.now());
        
        // Set relationships by fetching User entities
        if (request.getAssignedToId() != null) {
            User assignedUser = userRepository.findById(request.getAssignedToId())
                .orElseThrow(() -> new RuntimeException("Worker not found"));
            task.setAssignedTo(assignedUser);
        }
        
        if (request.getCreatedById() != null) {
            User creator = userRepository.findById(request.getCreatedById())
                .orElseThrow(() -> new RuntimeException("Creator not found"));
            task.setCreatedBy(creator);
        }
        
        return ResponseEntity.ok(recurringTaskRepository.save(task));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecurringTask(@PathVariable Long id) {
        recurringTaskRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/complete")
    public ResponseEntity<?> completeRecurringTask(@RequestBody Map<String, Object> request) {
        try {
            Long recurringTaskId = Long.parseLong(request.get("recurringTaskId").toString());
            Long userId = Long.parseLong(request.get("userId").toString());
            Boolean isCompleted = Boolean.parseBoolean(request.get("isCompleted").toString());
            String reason = (String) request.get("reason");
            String notes = (String) request.get("notes");
            LocalDate completionDate = LocalDate.parse(request.get("completionDate").toString());
            
            // FIXED: Added underscores
            Optional<RecurringTaskCompletion> existing = completionRepository
                    .findByRecurringTask_IdAndUser_IdAndCompletionDate(recurringTaskId, userId, completionDate);
            
            RecurringTaskCompletion completion;
            if (existing.isPresent()) {
                completion = existing.get();
            } else {
                completion = new RecurringTaskCompletion();
                Optional<RecurringTask> taskOpt = recurringTaskRepository.findById(recurringTaskId);
                Optional<User> userOpt = userRepository.findById(userId);
                
                if (taskOpt.isEmpty() || userOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body("Invalid task or user");
                }
                
                completion.setRecurringTask(taskOpt.get());
                completion.setUser(userOpt.get());
                completion.setCompletionDate(completionDate);
            }
            
            completion.setIsCompleted(isCompleted);
            completion.setNotCompletedReason(reason);
            completion.setNotes(notes);
            completion.setSubmittedAt(LocalDateTime.now());
            
            completionRepository.save(completion);
            
            return ResponseEntity.ok(completion);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/pending/{userId}")
    public ResponseEntity<?> getPendingRecurringTasks(@PathVariable Long userId) {
        try {
            List<RecurringTask> tasks = recurringTaskRepository.findByAssignedTo_IdAndIsActive(userId, true);
            
            List<Map<String, Object>> pendingTasks = new ArrayList<>();
            LocalDate today = LocalDate.now();
            
            for (RecurringTask task : tasks) {
                for (int i = 0; i < 7; i++) {
                    LocalDate date = today.minusDays(i);
                    
                    // FIXED: Added underscores
                    Optional<RecurringTaskCompletion> completion = completionRepository
                            .findByRecurringTask_IdAndUser_IdAndCompletionDate(task.getId(), userId, date);
                    
                    if (completion.isEmpty() || !completion.get().getIsCompleted()) {
                        Map<String, Object> taskData = new HashMap<>();
                        taskData.put("recurringTask", task);
                        taskData.put("dueDate", date);
                        taskData.put("isOverdue", date.isBefore(today));
                        taskData.put("completion", completion.orElse(null));
                        pendingTasks.add(taskData);
                    }
                }
            }
            
            return ResponseEntity.ok(pendingTasks);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}
